package com.aquashare.repository;

import com.aquashare.entity.TankerBooking;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TankerBookingRepository extends JpaRepository<TankerBooking, Long> {
    @EntityGraph(attributePaths = {"apartment", "supplier", "tanker", "driver", "driver.user"})
    Page<TankerBooking> findByApartmentIdOrderByCreatedAtDesc(Long apartmentId, Pageable pageable);

    @EntityGraph(attributePaths = {"apartment", "supplier", "tanker", "driver", "driver.user"})
    Page<TankerBooking> findBySupplierIdOrderByPriorityScoreDescCreatedAtDesc(Long supplierId, Pageable pageable);

    @EntityGraph(attributePaths = {"apartment", "supplier", "tanker", "driver", "driver.user"})
    List<TankerBooking> findByDriverIdOrderByScheduledDeliveryTimeAsc(Long driverId);

    @EntityGraph(attributePaths = {"apartment", "supplier", "tanker", "driver", "driver.user"})
    Optional<TankerBooking> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM TankerBooking b WHERE b.id = :id")
    Optional<TankerBooking> findByIdWithLock(Long id);

    @Query("SELECT COUNT(b) > 0 FROM TankerBooking b WHERE b.tanker.id = :tankerId " +
           "AND b.status IN :activeStatuses " +
           "AND b.scheduledDeliveryTime BETWEEN :windowStart AND :windowEnd")
    boolean existsConflictingBooking(Long tankerId, Collection<BookingStatus> activeStatuses,
                                     Instant windowStart, Instant windowEnd);

    List<TankerBooking> findByStatusIn(Collection<BookingStatus> statuses);

    List<TankerBooking> findByApartmentIdAndPriorityAndStatusIn(Long apartmentId, BookingPriority priority, Collection<BookingStatus> statuses);

    List<TankerBooking> findByApartmentIdAndStatusInOrderByScheduledDeliveryTimeAsc(Long apartmentId, Collection<BookingStatus> statuses);

    long countByStatusIn(Collection<BookingStatus> statuses);
    long countByPriorityAndStatusIn(BookingPriority priority, Collection<BookingStatus> statuses);
}
