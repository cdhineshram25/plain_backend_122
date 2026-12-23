package web.plain.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of the "inquiries" table = one submitted Consultation Inquiry form. */
@Entity
@Table(name = "inquiries")
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String referenceNumber;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 160)
    private String organization;

    @Column(nullable = false, length = 254)
    private String workEmail;

    @Column(length = 25)
    private String phone;

    @Column(nullable = false, length = 40)
    private String serviceInterest;

    @Column(nullable = false, length = 5000)
    private String details;

    @Column(nullable = false)
    private boolean consentGiven;

    @Column(nullable = false, length = 20)
    private String status;          // NEW, IN_PROGRESS, CONTACTED, CLOSED

    @Column(nullable = false)
    private Instant createdAt;

    protected Inquiry() {           // required by JPA
    }

    public Inquiry(String referenceNumber, String fullName, String organization, String workEmail,
                   String phone, String serviceInterest, String details) {
        this.referenceNumber = referenceNumber;
        this.fullName = fullName;
        this.organization = organization;
        this.workEmail = workEmail;
        this.phone = phone;
        this.serviceInterest = serviceInterest;
        this.details = details;
        this.consentGiven = true;   // only saved when the consent box was ticked
        this.status = "NEW";
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getReferenceNumber() { return referenceNumber; }
    public String getFullName() { return fullName; }
    public String getOrganization() { return organization; }
    public String getWorkEmail() { return workEmail; }
    public String getPhone() { return phone; }
    public String getServiceInterest() { return serviceInterest; }
    public String getDetails() { return details; }
    public boolean isConsentGiven() { return consentGiven; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
