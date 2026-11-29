package com.platform.bookingsystem.stay.repository;

import com.platform.bookingsystem.stay.entity.Stay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface StayRepository extends JpaRepository<Stay , Long> {

    List<Stay> findAllByOwner_IdAndActiveTrue(Long ownerId);

    List<Stay> findAllByOwner_Id(Long ownerId);

    Optional<Stay> findByIdAndOwner_Id(Long id, Long ownerId);

    List<Stay> findAllByActiveTrue();

    Optional<Stay> findByIdAndOwner_IdAndActiveTrue(
            Long id,
            Long ownerId
    );
}
