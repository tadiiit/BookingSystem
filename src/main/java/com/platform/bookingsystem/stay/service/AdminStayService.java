package com.platform.bookingsystem.stay.service;

import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.stay.dto.CreateStayRequest;
import com.platform.bookingsystem.stay.dto.StayResponse;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.stay.repository.StayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminStayService {

    private final StayRepository stayRepository;
    private final UserRepository userRepository;

    private User getVerifiedAdmin(String email) {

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
    public StayResponse create(String email, CreateStayRequest request) {

        User owner = getVerifiedAdmin(email);

        Stay stay = new Stay();

        stay.setName(request.name());
        stay.setDescription(request.description());
        stay.setAddress(request.address());
        stay.setCity(request.city());
        stay.setCountry(request.country());
        stay.setPricePerNight(request.pricePerNight());
        stay.setMaxGuests(request.maxGuests());
        stay.setActive(true);
        stay.setOwner(owner);

        return toResponse(stayRepository.save(stay));
    }

    @Transactional(readOnly = true)
    public List<StayResponse> getMyStays(String email) {

        User owner = getVerifiedAdmin(email);

        return stayRepository.findAllByOwner_Id(owner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StayResponse update(
            Long id,
            String email,
            CreateStayRequest request) {

        User owner = getVerifiedAdmin(email);

        Stay stay = stayRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Stay not found or access denied"));

        stay.setName(request.name());
        stay.setDescription(request.description());
        stay.setAddress(request.address());
        stay.setCity(request.city());
        stay.setCountry(request.country());
        stay.setPricePerNight(request.pricePerNight());
        stay.setMaxGuests(request.maxGuests());

        return toResponse(stayRepository.save(stay));
    }

    @Transactional
    public void delete(Long id, String email) {

        User owner = getVerifiedAdmin(email);

        Stay stay = stayRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Stay not found or access denied"));

        stayRepository.delete(stay);
    }

    private StayResponse toResponse(Stay stay) {

        return new StayResponse(
                stay.getId(),
                stay.getName(),
                stay.getDescription(),
                stay.getAddress(),
                stay.getCity(),
                stay.getCountry(),
                stay.getPricePerNight(),
                stay.getMaxGuests(),
                stay.isActive()
        );
    }
}
