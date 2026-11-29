package com.platform.bookingsystem.service.repository;

import com.platform.bookingsystem.service.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository
        extends JpaRepository<ServiceEntity, Long> {

    List<ServiceEntity> findAllByOwner_Id(Long ownerId);

    List<ServiceEntity> findAllByOwner_IdAndActiveTrue(Long ownerId);

    Optional<ServiceEntity> findByIdAndOwner_Id(
            Long id, Long ownerId);

    Optional<ServiceEntity> findByIdAndOwner_IdAndActiveTrue(
            Long id,
            Long ownerId
    );
}
