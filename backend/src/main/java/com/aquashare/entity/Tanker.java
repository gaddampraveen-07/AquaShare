package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tankers")
public class Tanker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private TankerSupplier supplier;

    @Column(name = "registration_number", nullable = false, unique = true, length = 40)
    private String registrationNumber;

    @Column(name = "capacity_litres", nullable = false)
    private int capacityLitres;

    @Column(name = "price_per_trip", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerTrip;

    @Column(nullable = false, length = 30)
    private String status = "AVAILABLE";

    @Column(name = "under_maintenance", nullable = false)
    private boolean underMaintenance = false;

    @Column(name = "last_sanitized_at")
    private Instant lastSanitizedAt;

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
    public TankerSupplier getSupplier() { return supplier; }
    public void setSupplier(TankerSupplier supplier) { this.supplier = supplier; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public int getCapacityLitres() { return capacityLitres; }
    public void setCapacityLitres(int capacityLitres) { this.capacityLitres = capacityLitres; }
    public BigDecimal getPricePerTrip() { return pricePerTrip; }
    public void setPricePerTrip(BigDecimal pricePerTrip) { this.pricePerTrip = pricePerTrip; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isUnderMaintenance() { return underMaintenance; }
    public void setUnderMaintenance(boolean underMaintenance) { this.underMaintenance = underMaintenance; }
    public Instant getLastSanitizedAt() { return lastSanitizedAt; }
    public void setLastSanitizedAt(Instant lastSanitizedAt) { this.lastSanitizedAt = lastSanitizedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
