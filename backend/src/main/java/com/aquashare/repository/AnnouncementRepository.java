package com.aquashare.repository;

import com.aquashare.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    @Query("SELECT a FROM Announcement a WHERE a.active = true AND (a.apartment.id = :apartmentId OR a.apartment IS NULL) ORDER BY a.createdAt DESC")
    List<Announcement> findActiveForApartment(Long apartmentId);

    List<Announcement> findByActiveTrueOrderByCreatedAtDesc();
}
