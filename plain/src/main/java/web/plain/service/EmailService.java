package web.plain.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import web.plain.model.Inquiry;

/**
 * Sends two plain-text emails per inquiry: one to your team, one confirmation to the visitor.
 * A mail failure is only logged: the inquiry is already saved in the database.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private static final Map<String, String> SERVICE_LABELS = Map.of(
            "military-training", "Military Training",
            "section-508-compliance", "Section 508 Compliance",
            "workforce-development", "Workforce Development",
            "professional-seminars", "Professional Seminars",
            "other", "Other / Not Sure");

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean enabled;
    private final String from;
    private final String notifyTo;
    private final String companyName;
    private final String businessHours;

    public EmailService(ObjectProvider<JavaMailSender> mailSender,
                        @Value("${app.mail.enabled:false}") boolean enabled,
                        @Value("${app.mail.from:}") String from,
                        @Value("${app.mail.notify-to:}") String notifyTo,
                        @Value("${app.company-name:Sesson Strategic Solutions LLC}") String companyName,
                        @Value("${app.business-hours:Monday - Friday, 8:00 AM - 5:00 PM EST}") String businessHours) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
        this.notifyTo = notifyTo;
        this.companyName = companyName;
        this.businessHours = businessHours;
    }

    @Async
    public void sendNotifications(Inquiry i) {
        String ref = i.getReferenceNumber();
        String service = SERVICE_LABELS.getOrDefault(i.getServiceInterest(), i.getServiceInterest());

        // 1) to your team. Reply-To = the visitor, so "Reply" answers them directly.
        String teamBody = String.join("\n",
                "A new consultation inquiry was submitted through the website.",
                "",
                "Reference:    " + ref,
                "Received:     " + i.getCreatedAt(),
                "Name:         " + i.getFullName(),
                "Organization: " + i.getOrganization(),
                "Work email:   " + i.getWorkEmail(),
                "Phone:        " + (i.getPhone() == null ? "(not provided)" : i.getPhone()),
                "Service:      " + service,
                "",
                "Project / inquiry details:",
                i.getDetails());
        send(ref, notifyTo, i.getWorkEmail(),
                "New consultation inquiry " + ref + " - " + i.getOrganization(), teamBody);

        // 2) confirmation to the visitor. Reply-To = your inbox.
        String replyBody = String.join("\n",
                "Dear " + i.getFullName() + ",",
                "",
                "Thank you for contacting " + companyName + ". We received your consultation inquiry about "
                        + service + ".",
                "",
                "Your reference number is " + ref + ".",
                "",
                "A member of our team will respond during business hours (" + businessHours + ").",
                "",
                "Sincerely,",
                companyName,
                "Mission-Focused. Results-Driven.");
        send(ref, i.getWorkEmail(), notifyTo, "We received your inquiry (" + ref + ")", replyBody);
    }

    private void send(String ref, String to, String replyTo, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!enabled || sender == null) {
            log.info("Email is switched off (app.mail.enabled=false); skipped an email for inquiry {}", ref);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            if (replyTo != null) {
                message.setReplyTo(replyTo);
            }
            message.setSubject(subject.replaceAll("[\\r\\n]+", " "));   // blocks header injection
            message.setText(body);
            sender.send(message);
            log.info("Email sent for inquiry {}", ref);
        } catch (MailException ex) {
            log.error("Could not send email for inquiry {}: {}", ref, ex.getMessage());
        }
    }
}
