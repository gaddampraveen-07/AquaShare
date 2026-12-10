package com.aquashare.entity;

import com.aquashare.enums.SharedOrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shared_orders")
public class SharedOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_code", nullable = false, unique = true, length = 40)
    private String orderCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "initiator_apartment_id", nullable = false)
    private Apartment initiatorApartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private TankerSupplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tanker_id")
    private Tanker tanker;

    @Column(name = "recommended_capacity_litres", nullable = false)
    private int recommendedCapacityLitres;

    @Column(name = "total_requested_litres", nullable = false)
    private int totalRequestedLitres;

    @Column(name = "estimated_total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedTotalCost;

    @Column(name = "individual_solo_cost_sum", nullable = false, precision = 12, scale = 2)
    private BigDecimal individualSoloCostSum = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SharedOrderStatus status = SharedOrderStatus.OPEN;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "scheduled_delivery_time", nullable = false)
    private Instant scheduledDeliveryTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private TankerBooking booking;

    @OneToMany(mappedBy = "sharedOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SharedOrderParticipant> participants = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public Apartment getInitiatorApartment() { return initiatorApartment; }
    public void setInitiatorApartment(Apartment initiatorApartment) { this.initiatorApartment = initiatorApartment; }
    public TankerSupplier getSupplier() { return supplier; }
    public void setSupplier(TankerSupplier supplier) { this.supplier = supplier; }
    public Tanker getTanker() { return tanker; }
    public void setTanker(Tanker tanker) { this.tanker = tanker; }
    public int getRecommendedCapacityLitres() { return recommendedCapacityLitres; }
    public void setRecommendedCapacityLitres(int recommendedCapacityLitres) { this.recommendedCapacityLitres = recommendedCapacityLitres; }
    public int getTotalRequestedLitres() { return totalRequestedLitres; }
    public void setTotalRequestedLitres(int totalRequestedLitres) { this.totalRequestedLitres = totalRequestedLitres; }
    public BigDecimal getEstimatedTotalCost() { return estimatedTotalCost; }
    public void setEstimatedTotalCost(BigDecimal estimatedTotalCost) { this.estimatedTotalCost = estimatedTotalCost; }
    public BigDecimal getIndividualSoloCostSum() { return individualSoloCostSum; }
    public void setIndividualSoloCostSum(BigDecimal individualSoloCostSum) { this.individualSoloCostSum = individualSoloCostSum; }
    public SharedOrderStatus getStatus() { return status; }
    public void setStatus(SharedOrderStatus status) { this.status = status; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public Instant getScheduledDeliveryTime() { return scheduledDeliveryTime; }
    public void setScheduledDeliveryTime(Instant scheduledDeliveryTime) { this.scheduledDeliveryTime = scheduledDeliveryTime; }
    public TankerBooking getBooking() { return booking; }
    public void setBooking(TankerBooking booking) { this.booking = booking; }
    public List<SharedOrderParticipant> getParticipants() { return participants; }
    public void setParticipants(List<SharedOrderParticipant> participants) { this.participants = participants; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
