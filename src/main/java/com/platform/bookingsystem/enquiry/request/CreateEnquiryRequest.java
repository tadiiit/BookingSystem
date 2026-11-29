package com.platform.bookingsystem.enquiry.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateEnquiryRequest(

        @NotBlank
        @Size(max = 100)
        String customerName,

        @NotBlank
        @Email
        @Size(max = 150)
        String customerEmail,

        @Size(max = 25)
        String customerPhone,

        @Size(max = 150)
        String subject,

        @NotBlank
        @Size(max = 5000)
        String message,

        Long stayId,

        LocalDate checkIn,

        LocalDate checkOut,

        @Min(1)
        @Max(100)
        Integer numberOfGuests

) {
}