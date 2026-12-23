package web.plain.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Service;

import web.plain.dto.InquiryRequest;
import web.plain.model.Inquiry;
import web.plain.repository.InquiryRepository;

/** Business logic: clean the input, save it to the database, then trigger the emails. */
@Service
public class InquiryService {

    // no 0/O/1/I so a reference number read over the phone is unambiguous
    private static final String REF_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter REF_DATE =
            DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final SecureRandom random = new SecureRandom();
    private final InquiryRepository repository;
    private final EmailService emailService;

    public InquiryService(InquiryRepository repository, EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    public Inquiry submit(InquiryRequest request) {
        Inquiry inquiry = new Inquiry(
                uniqueReferenceNumber(),
                singleLine(request.fullName()),
                singleLine(request.organization()),
                request.workEmail().trim().toLowerCase(Locale.ROOT),
                blankToNull(singleLine(request.phone())),
                request.serviceInterest().trim(),
                multiLine(request.details()));

        Inquiry saved = repository.save(inquiry);   // committed to the database here
        emailService.sendNotifications(saved);      // runs in the background (@Async)
        return saved;
    }

    /** Format: SSS-20261208-K7M2QX */
    public String newReferenceNumber() {
        StringBuilder sb = new StringBuilder("SSS-")
                .append(REF_DATE.format(Instant.now()))
                .append('-');
        for (int i = 0; i < 6; i++) {
            sb.append(REF_CHARS.charAt(random.nextInt(REF_CHARS.length())));
        }
        return sb.toString();
    }

    private String uniqueReferenceNumber() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = newReferenceNumber();
            if (!repository.existsByReferenceNumber(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique reference number");
    }

    /** One-line fields: line breaks/control characters become spaces, repeated spaces collapse. */
    private static String singleLine(String value) {
        return value == null ? null : value.replaceAll("\\p{Cntrl}", " ").replaceAll("\\s+", " ").trim();
    }

    /** Message text: keep line breaks and tabs, remove other control characters. */
    private static String multiLine(String value) {
        String n = value.replace("\r\n", "\n").replace('\r', '\n');
        return n.replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "").trim();
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
