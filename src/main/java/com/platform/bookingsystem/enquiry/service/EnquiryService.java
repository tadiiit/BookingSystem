package com.platform.bookingsystem.enquiry.service;

import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.enquiry.entity.Enquiry;
import com.platform.bookingsystem.enquiry.entity.EnquiryStatus;
import com.platform.bookingsystem.enquiry.repository.EnquiryRepository;
import com.platform.bookingsystem.enquiry.request.CreateEnquiryRequest;
import com.platform.bookingsystem.enquiry.request.EnquiryResponse;
import com.platform.bookingsystem.enquiry.request.UpdateEnquiryStatusRequest;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.stay.repository.StayRepository;
import com.platform.bookingsystem.website.entity.Website;
import com.platform.bookingsystem.website.repository.WebsiteRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EnquiryService {

    private final EnquiryRepository enquiryRepository;
    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;
    private final StayRepository stayRepository;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            WebsiteRepository websiteRepository,
            UserRepository userRepository,
            StayRepository stayRepository
    ) {
        this.enquiryRepository = enquiryRepository;
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
        this.stayRepository = stayRepository;
    }

    // PUBLIC: Create enquiry
    public EnquiryResponse createEnquiry(
            String apiKey,
            CreateEnquiryRequest request
    ) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid website API key"
                ));

        User owner = website.getOwner();

        if (owner == null || !owner.isEnabled() || !owner.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Website owner is not active"
            );
        }

        validateDates(request.checkIn(), request.checkOut());

        Stay stay = null;

        if (request.stayId() != null) {

            stay = stayRepository
                    .findByIdAndOwner_Id(request.stayId(), owner.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Stay not found"
                    ));

            if (!stay.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "This stay is not currently available for enquiries"
                );
            }
        }

        Enquiry enquiry = new Enquiry();

        enquiry.setWebsite(website);
        enquiry.setOwner(owner);
        enquiry.setStay(stay);

        enquiry.setCustomerName(request.customerName().trim());
        enquiry.setCustomerEmail(request.customerEmail().trim());
        enquiry.setCustomerPhone(request.customerPhone());
        enquiry.setSubject(request.subject());
        enquiry.setMessage(request.message().trim());

        enquiry.setCheckIn(request.checkIn());
        enquiry.setCheckOut(request.checkOut());
        enquiry.setNumberOfGuests(request.numberOfGuests());

        enquiry.setStatus(EnquiryStatus.NEW);

        Enquiry saved = enquiryRepository.save(enquiry);

        return toResponse(saved);
    }

    // ADMIN: Get all enquiries belonging to owner
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<EnquiryResponse> getMyEnquiries(String email) {

        User owner = getOwner(email);

        return enquiryRepository
                .findAllByOwner_IdOrderByCreatedAtDesc(owner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ADMIN: Get single enquiry
    @Transactional(Transactional.TxType.SUPPORTS)
    public EnquiryResponse getEnquiry(Long enquiryId, String email) {

        User owner = getOwner(email);

        Enquiry enquiry = enquiryRepository
                .findByIdAndOwner_Id(enquiryId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enquiry not found"
                ));

        return toResponse(enquiry);
    }

    // ADMIN: Update enquiry status
    public EnquiryResponse updateEnquiryStatus(
            Long enquiryId,
            String email,
            UpdateEnquiryStatusRequest request
    ) {

        User owner = getOwner(email);

        Enquiry enquiry = enquiryRepository
                .findByIdAndOwner_Id(enquiryId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enquiry not found"
                ));

        enquiry.setStatus(request.status());

        Enquiry updated = enquiryRepository.save(enquiry);

        return toResponse(updated);
    }

    // Get verified owner
    private User getOwner(String email) {

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (!owner.isEnabled() || !owner.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not active or verified"
            );
        }

        return owner;
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {

        if ((checkIn == null) != (checkOut == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both check-in and check-out dates must be provided together"
            );
        }

        if (checkIn != null && !checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out must be after check-in"
            );
        }
    }

    private EnquiryResponse toResponse(Enquiry enquiry) {

        return new EnquiryResponse(
                enquiry.getId(),
                enquiry.getWebsite().getId(),
                enquiry.getStay() != null
                        ? enquiry.getStay().getId() : null,
                enquiry.getStay() != null
                        ? enquiry.getStay().getName() : null,
                enquiry.getCustomerName(),
                enquiry.getCustomerEmail(),
                enquiry.getCustomerPhone(),
                enquiry.getSubject(),
                enquiry.getMessage(),
                enquiry.getCheckIn(),
                enquiry.getCheckOut(),
                enquiry.getNumberOfGuests(),
                enquiry.getStatus(),
                enquiry.getCreatedAt(),
                enquiry.getUpdatedAt()
        );
    }
}