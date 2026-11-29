package com.platform.bookingsystem.enquiry.request;

import com.platform.bookingsystem.enquiry.entity.EnquiryStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateEnquiryStatusRequest(

        @NotNull
        EnquiryStatus status

) {
}
