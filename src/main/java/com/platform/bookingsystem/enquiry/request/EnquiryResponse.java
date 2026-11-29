package com.platform.bookingsystem.enquiry.request;

import com.platform.bookingsystem.enquiry.entity.EnquiryStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EnquiryResponse(

        Long id,

        Long websiteId,

        Long stayId,

        String stayName,

        String customerName,

        String customerEmail,

        String customerPhone,

        String subject,

        String message,

        LocalDate checkIn,

        LocalDate checkOut,

        Integer numberOfGuests,

        EnquiryStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}