package com.platform.bookingsystem.enquiry.repository;

import com.platform.bookingsystem.enquiry.entity.Enquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    List<Enquiry> findAllByOwner_IdOrderByCreatedAtDesc(Long ownerId);

    Optional<Enquiry> findByIdAndOwner_Id(Long id, Long ownerId);
}
