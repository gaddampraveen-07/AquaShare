package com.aquashare.repository;

import com.aquashare.entity.SharedOrderParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SharedOrderParticipantRepository extends JpaRepository<SharedOrderParticipant, Long> {
    Optional<SharedOrderParticipant> findBySharedOrderIdAndApartmentId(Long sharedOrderId, Long apartmentId);
}
