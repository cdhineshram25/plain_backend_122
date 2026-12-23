package web.plain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.plain.model.Inquiry;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    boolean existsByReferenceNumber(String referenceNumber);
}
