
package com.platform.bookingsystem.calender.service;

import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.calender.dto.CalendarDayResponse;
import com.platform.bookingsystem.calender.dto.CalendarResponse;
import com.platform.bookingsystem.calender.dto.CreateDateBlockRequest;
import com.platform.bookingsystem.calender.dto.DateBlockResponse;
import com.platform.bookingsystem.calender.entity.StayDateBlock;
import com.platform.bookingsystem.calender.repository.StayDateBlockRepository;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.stay.repository.StayRepository;
import com.platform.bookingsystem.website.entity.Website;
import com.platform.bookingsystem.website.repository.WebsiteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CalendarService {

    private final StayDateBlockRepository blockRepository;
    private final StayRepository stayRepository;
    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;

    public CalendarService(
            StayDateBlockRepository blockRepository,
            StayRepository stayRepository,
            WebsiteRepository websiteRepository,
            UserRepository userRepository
    ) {
        this.blockRepository = blockRepository;
        this.stayRepository = stayRepository;
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
    }

    // PUBLIC: Get calendar for a stay
    @Transactional(readOnly = true)
    public CalendarResponse getPublicCalendar(
            String apiKey,
            Long stayId,
            LocalDate from,
            LocalDate to
    ) {
        Website website = getWebsite(apiKey);

        Stay stay = getPublicStay(stayId, website.getOwner().getId());

        validateRange(from, to);

        // Calendar display uses an inclusive end date.
        // Database block ranges use an exclusive end date.
        List<StayDateBlock> blocks =
                blockRepository
                        .findAllByStay_IdAndStartDateLessThanAndEndDateGreaterThanOrderByStartDateAsc(
                                stayId,
                                to.plusDays(1),
                                from
                        );

        List<CalendarDayResponse> days = new ArrayList<>();

        for (LocalDate date = from;
             !date.isAfter(to);
             date = date.plusDays(1)) {

            LocalDate currentDate = date;

            boolean blocked = blocks.stream().anyMatch(block ->
                    !currentDate.isBefore(block.getStartDate())
                            && currentDate.isBefore(block.getEndDate())
            );

            days.add(new CalendarDayResponse(
                    currentDate,
                    blocked ? "UNAVAILABLE" : "AVAILABLE",
                    stay.getPricePerNight()
            ));
        }

        return new CalendarResponse(
                stay.getId(),
                stay.getName(),
                days
        );
    }

    // PUBLIC: Check requested date availability
    @Transactional(readOnly = true)
    public boolean checkAvailability(
            String apiKey,
            Long stayId,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        Website website = getWebsite(apiKey);

        getPublicStay(stayId, website.getOwner().getId());

        validateRange(checkIn, checkOut);

        return !blockRepository
                .existsByStay_IdAndStartDateLessThanAndEndDateGreaterThan(
                        stayId,
                        checkOut,
                        checkIn
                );
    }

    // ADMIN: Create manual date block
    public DateBlockResponse createBlock(
            Long stayId,
            String email,
            CreateDateBlockRequest request
    ) {
        User owner = getOwner(email);

        Stay stay = stayRepository
                .findByIdAndOwner_Id(stayId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stay not found"
                ));

        validateRange(request.startDate(), request.endDate());

        // Verify the selected website belongs to this owner.
        Website website = websiteRepository
                .findByIdAndOwner_IdAndActiveTrue(
                        request.websiteId(),
                        owner.getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active website not found"
                ));

        boolean overlap = blockRepository
                .existsByStay_IdAndStartDateLessThanAndEndDateGreaterThan(
                        stayId,
                        request.endDate(),
                        request.startDate()
                );

        if (overlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "These dates are already blocked"
            );
        }

        StayDateBlock block = new StayDateBlock();
        block.setStay(stay);
        block.setOwner(owner);
        block.setWebsite(website);
        block.setStartDate(request.startDate());
        block.setEndDate(request.endDate());
        block.setReason(request.reason());

        return toBlockResponse(blockRepository.save(block));
    }

    // ADMIN: View all owner's blocked dates
    @Transactional(readOnly = true)
    public List<DateBlockResponse> getOwnerCalendar(
            String email,
            LocalDate from,
            LocalDate to
    ) {
        User owner = getOwner(email);

        validateRange(from, to);

        return blockRepository
                .findAllByOwner_IdAndStartDateLessThanAndEndDateGreaterThanOrderByStartDateAsc(
                        owner.getId(),
                        to.plusDays(1),
                        from
                )
                .stream()
                .map(this::toBlockResponse)
                .toList();
    }

    // ADMIN: Delete date block
    public void deleteBlock(Long blockId, String email) {

        User owner = getOwner(email);

        StayDateBlock block = blockRepository
                .findByIdAndOwner_Id(blockId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Date block not found"
                ));

        blockRepository.delete(block);
    }

    private Website getWebsite(String apiKey) {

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

        return website;
    }

    private Stay getPublicStay(Long stayId, Long ownerId) {

        Stay stay = stayRepository
                .findByIdAndOwner_Id(stayId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stay not found"
                ));

        if (!stay.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Stay not found"
            );
        }

        return stay;
    }

    private User getOwner(String email) {

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (!owner.isEnabled() || !owner.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Owner account is not active"
            );
        }

        return owner;
    }

    private void validateRange(LocalDate from, LocalDate to) {

        if (from == null || to == null || !to.isAfter(from)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid date range. End date must be after start date."
            );
        }

        if (from.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be in the past"
            );
        }

        if (to.isAfter(from.plusMonths(18))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Calendar range cannot exceed 18 months"
            );
        }
    }

    private DateBlockResponse toBlockResponse(StayDateBlock block) {

        return new DateBlockResponse(
                block.getId(),
                block.getStay().getId(),
                block.getStartDate(),
                block.getEndDate(),
                block.getReason()
        );
    }
}
