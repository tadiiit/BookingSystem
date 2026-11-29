package com.platform.bookingsystem.addon.repository;

import com.platform.bookingsystem.addon.entity.Addon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddonRepository extends JpaRepository<Addon, Long> {

    List<Addon> findAllByOwner_Id(Long ownerId);

    List<Addon> findAllByOwner_IdAndActiveTrue(Long ownerId);

    Optional<Addon> findByIdAndOwner_Id(Long id, Long ownerId);

    Optional<Addon> findByIdAndOwner_IdAndActiveTrue(
            Long id,
            Long ownerId
    );
}
