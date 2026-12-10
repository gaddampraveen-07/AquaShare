package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "shared_order_participants",
       uniqueConstraints = @UniqueConstraint(columnNames = {"shared_order_id", "apartment_id"}))
public class SharedOrderParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shared_order_id", nullable = false)
    private SharedOrder sharedOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "requested_litres", nullable = false)
    private int requestedLitres;

    @Column(name = "calculated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal calculatedCost;

    @Column(name = "estimated_savings", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedSavings = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean confirmed = false;

    @Column(nullable = false, length = 30)
    private String status = "JOINED";

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @PrePersist
    protected void onCreate() {
        this.joinedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SharedOrder getSharedOrder() { return sharedOrder; }
    public void setSharedOrder(SharedOrder sharedOrder) { this.sharedOrder = sharedOrder; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public int getRequestedLitres() { return requestedLitres; }
    public void setRequestedLitres(int requestedLitres) { this.requestedLitres = requestedLitres; }
    public BigDecimal getCalculatedCost() { return calculatedCost; }
    public void setCalculatedCost(BigDecimal calculatedCost) { this.calculatedCost = calculatedCost; }
    public BigDecimal getEstimatedSavings() { return estimatedSavings; }
    public void setEstimatedSavings(BigDecimal estimatedSavings) { this.estimatedSavings = estimatedSavings; }
    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
}
