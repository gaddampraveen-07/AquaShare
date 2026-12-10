package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "water_tanks")
public class WaterTank {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "tank_name", nullable = false, length = 100)
    private String tankName;

    @Column(name = "tank_type", nullable = false, length = 40)
    private String tankType = "OVERHEAD";

    @Column(name = "capacity_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal capacityLitres;

    @Column(name = "current_level_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentLevelLitres = BigDecimal.ZERO;

    @Column(name = "min_threshold_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal minThresholdLitres = new BigDecimal("1000.00");

    @Column(name = "under_maintenance", nullable = false)
    private boolean underMaintenance = false;

    @Column(name = "maintenance_notes", length = 500)
    private String maintenanceNotes;

    @Column(name = "last_reading_at")
    private Instant lastReadingAt;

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
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public String getTankName() { return tankName; }
    public void setTankName(String tankName) { this.tankName = tankName; }
    public String getTankType() { return tankType; }
    public void setTankType(String tankType) { this.tankType = tankType; }
    public BigDecimal getCapacityLitres() { return capacityLitres; }
    public void setCapacityLitres(BigDecimal capacityLitres) { this.capacityLitres = capacityLitres; }
    public BigDecimal getCurrentLevelLitres() { return currentLevelLitres; }
    public void setCurrentLevelLitres(BigDecimal currentLevelLitres) { this.currentLevelLitres = currentLevelLitres; }
    public BigDecimal getMinThresholdLitres() { return minThresholdLitres; }
    public void setMinThresholdLitres(BigDecimal minThresholdLitres) { this.minThresholdLitres = minThresholdLitres; }
    public boolean isUnderMaintenance() { return underMaintenance; }
    public void setUnderMaintenance(boolean underMaintenance) { this.underMaintenance = underMaintenance; }
    public String getMaintenanceNotes() { return maintenanceNotes; }
    public void setMaintenanceNotes(String maintenanceNotes) { this.maintenanceNotes = maintenanceNotes; }
    public Instant getLastReadingAt() { return lastReadingAt; }
    public void setLastReadingAt(Instant lastReadingAt) { this.lastReadingAt = lastReadingAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
