package com.platform.bookingsystem.calender.repository;

import com.platform.bookingsystem.calender.entity.StayDateBlock;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.website.entity.Website;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StayDateBlockRepository
        extends JpaRepository<StayDateBlock, Long> {

    boolean existsByStay_IdAndStartDateLessThanAndEndDateGreaterThan(
            Long stayId,
            LocalDate checkOut,
            LocalDate checkIn
    );

    List<StayDateBlock> findAllByStay_IdAndStartDateLessThanAndEndDateGreaterThanOrderByStartDateAsc(
            Long stayId,
            LocalDate to,
            LocalDate from
    );

    List<StayDateBlock> findAllByOwner_IdAndStartDateLessThanAndEndDateGreaterThanOrderByStartDateAsc(
            Long ownerId,
            LocalDate to,
            LocalDate from
    );

    Optional<StayDateBlock> findByIdAndOwner_Id(Long id, Long ownerId);


}