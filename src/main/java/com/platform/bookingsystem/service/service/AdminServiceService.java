package com.platform.bookingsystem.service.service;

import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.service.dto.CreateServiceRequest;
import com.platform.bookingsystem.service.dto.ServiceResponse;
import com.platform.bookingsystem.service.entity.ServiceEntity;
import com.platform.bookingsystem.service.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceService {

    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    private User getVerifiedOwner(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new AccessDeniedException(
                    "Account verification required");
        }

        return user;
    }

    @Transactional
    public ServiceResponse create(
            String email, CreateServiceRequest request) {

        User owner = getVerifiedOwner(email);

        ServiceEntity service = new ServiceEntity();

        service.setName(request.name());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setDurationMinutes(request.durationMinutes());
        service.setActive(true);
        service.setOwner(owner);

        return toResponse(serviceRepository.save(service));
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getMyServices(String email) {

        User owner = getVerifiedOwner(email);

        return serviceRepository
                .findAllByOwner_Id(owner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ServiceResponse update(
            Long id,
            String email,
            CreateServiceRequest request) {

        User owner = getVerifiedOwner(email);

        ServiceEntity service = serviceRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Service not found or access denied"));

        service.setName(request.name());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setDurationMinutes(request.durationMinutes());

        return toResponse(serviceRepository.save(service));
    }

    @Transactional
    public void delete(Long id, String email) {

        User owner = getVerifiedOwner(email);

        ServiceEntity service = serviceRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Service not found or access denied"));

        serviceRepository.delete(service);
    }

    private ServiceResponse toResponse(ServiceEntity service) {

        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getDurationMinutes(),
                service.isActive()
        );
    }
}
