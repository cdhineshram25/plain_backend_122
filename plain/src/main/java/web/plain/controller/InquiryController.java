package web.plain.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import web.plain.dto.ApiResponse;
import web.plain.dto.InquiryRequest;
import web.plain.model.Inquiry;
import web.plain.service.InquiryService;
import web.plain.service.RateLimiter;

/** POST /api/inquiries  - called by the "Request Consultation" button on contact.html */
@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private static final Logger log = LoggerFactory.getLogger(InquiryController.class);

    private static final String SUCCESS_MESSAGE =
            "Thank you. Your consultation request has been received and our team will respond shortly.";

    private final InquiryService inquiryService;
    private final RateLimiter rateLimiter;

    public InquiryController(InquiryService inquiryService, RateLimiter rateLimiter) {
        this.inquiryService = inquiryService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> submit(@Valid @RequestBody InquiryRequest request,
                                              HttpServletRequest http) {
        // 1) too many submissions from the same visitor?
        if (!rateLimiter.tryAcquire(http.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ApiResponse.error(
                    "Too many submissions from your network. Please try again later or contact us directly."));
        }

        // 2) honeypot: only bots fill the hidden field. Pretend it worked, store nothing.
        if (request.website() != null && !request.website().isBlank()) {
            log.warn("Honeypot field was filled in; submission discarded");
            return created(ApiResponse.ok(inquiryService.newReferenceNumber(), SUCCESS_MESSAGE));
        }

        // 3) save to the database + send emails
        Inquiry saved = inquiryService.submit(request);
        log.info("Inquiry {} saved", saved.getReferenceNumber());
        return created(ApiResponse.ok(saved.getReferenceNumber(), SUCCESS_MESSAGE));
    }

    private static ResponseEntity<ApiResponse> created(ApiResponse body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}
