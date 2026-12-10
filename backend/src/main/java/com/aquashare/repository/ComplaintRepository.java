package com.aquashare.repository;

import com.aquashare.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    @EntityGraph(attributePaths = {"apartment", "submittedBy"})
    Page<Complaint> findByApartmentIdOrderByCreatedAtDesc(Long apartmentId, Pageable pageable);

    @EntityGraph(attributePaths = {"apartment", "submittedBy"})
    Page<Complaint> findBySubmittedByIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"apartment", "submittedBy"})
    Page<Complaint> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
