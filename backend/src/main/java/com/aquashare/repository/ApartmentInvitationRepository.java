package com.aquashare.repository;

import com.aquashare.entity.ApartmentInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApartmentInvitationRepository extends JpaRepository<ApartmentInvitation, Long> {
    Optional<ApartmentInvitation> findByCodeIgnoreCase(String code);
    List<ApartmentInvitation> findByApartmentIdOrderByCreatedAtDesc(Long apartmentId);
}
