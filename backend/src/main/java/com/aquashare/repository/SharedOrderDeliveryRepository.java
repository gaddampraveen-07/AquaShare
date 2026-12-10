package com.aquashare.repository;

import com.aquashare.entity.SharedOrderDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SharedOrderDeliveryRepository extends JpaRepository<SharedOrderDelivery, Long> {
    List<SharedOrderDelivery> findBySharedOrderId(Long sharedOrderId);
}
