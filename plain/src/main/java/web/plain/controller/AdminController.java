package web.plain.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import web.plain.dto.ApiResponse;
import web.plain.model.Inquiry;
import web.plain.repository.InquiryRepository;

/**
 * Staff-only list of the latest 200 inquiries (newest first), used by /admin.html.
 * Needs the header X-Admin-Key = app.admin.key. If app.admin.key is blank this endpoint is off.
 */
@RestController
@RequestMapping("/api/admin/inquiries")
public class AdminController {

    private final InquiryRepository repository;
    private final String adminKey;

    public AdminController(InquiryRepository repository, @Value("${app.admin.key:}") String adminKey) {
        this.repository = repository;
        this.adminKey = adminKey;
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestHeader(value = "X-Admin-Key", required = false) String key) {
        if (adminKey == null || adminKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Admin page is disabled."));
        }
        // MessageDigest.isEqual compares in constant time (prevents timing attacks)
        if (key == null || !MessageDigest.isEqual(
                adminKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Unauthorized."));
        }
        List<Inquiry> items = repository
                .findAll(PageRequest.of(0, 200, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent();
        return ResponseEntity.ok(items);
    }
}
