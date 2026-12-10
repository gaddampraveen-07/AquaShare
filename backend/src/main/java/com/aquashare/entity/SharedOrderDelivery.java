package com.aquashare.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "shared_order_deliveries")
public class SharedOrderDelivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shared_order_id", nullable = false)
    private SharedOrder sharedOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "allocated_litres", nullable = false)
    private int allocatedLitres;

    @Column(name = "delivered_litres")
    private Integer deliveredLitres;

    @Column(name = "delivery_status", nullable = false, length = 30)
    private String deliveryStatus = "PENDING";

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SharedOrder getSharedOrder() { return sharedOrder; }
    public void setSharedOrder(SharedOrder sharedOrder) { this.sharedOrder = sharedOrder; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public int getAllocatedLitres() { return allocatedLitres; }
    public void setAllocatedLitres(int allocatedLitres) { this.allocatedLitres = allocatedLitres; }
    public Integer getDeliveredLitres() { return deliveredLitres; }
    public void setDeliveredLitres(Integer deliveredLitres) { this.deliveredLitres = deliveredLitres; }
    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
}
