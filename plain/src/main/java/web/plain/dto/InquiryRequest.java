package web.plain.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The JSON the Contact page sends. One field per input on the Consultation Inquiry form. */
public record InquiryRequest(

        @NotBlank(message = "Full name is required.")
        @Size(max = 120, message = "Full name must be 120 characters or fewer.")
        String fullName,

        @NotBlank(message = "Organization / agency is required.")
        @Size(max = 160, message = "Organization must be 160 characters or fewer.")
        String organization,

        @NotBlank(message = "Work email is required.")
        @Size(max = 254, message = "Email must be 254 characters or fewer.")
        @Email(regexp = "^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$", message = "Please enter a valid email address.")
        String workEmail,

        // optional: empty is fine, otherwise digits and + ( ) - . x only
        @Pattern(regexp = "^$|^[0-9+()\\-. xX]{7,25}$", message = "Please enter a valid phone number.")
        String phone,

        // must match the option values of the dropdown in contact.html
        @NotBlank(message = "Please select a service area.")
        @Pattern(regexp = "^$|military-training|section-508-compliance|workforce-development|professional-seminars|other",
                 message = "Please select a valid service area.")
        String serviceInterest,

        @NotBlank(message = "Project / inquiry details are required.")
        @Size(min = 10, max = 5000, message = "Details must be between 10 and 5000 characters.")
        String details,

        @AssertTrue(message = "You must consent before submitting.")
        boolean consent,

        /** Honeypot: hidden on the page. Real visitors leave it empty, bots fill it in. */
        String website) {
}
