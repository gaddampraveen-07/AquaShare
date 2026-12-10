package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "water_level_readings")
public class WaterLevelReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tank_id", nullable = false)
    private WaterTank tank;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "level_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal levelLitres;

    @Column(name = "consumption_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal consumptionLitres = BigDecimal.ZERO;

    @Column(name = "municipal_supply_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal municipalSupplyLitres = BigDecimal.ZERO;

    @Column(name = "tanker_supply_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal tankerSupplyLitres = BigDecimal.ZERO;

    @Column(name = "source_type", nullable = false, length = 30)
    private String sourceType = "MANUAL";

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public WaterTank getTank() { return tank; }
    public void setTank(WaterTank tank) { this.tank = tank; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public BigDecimal getLevelLitres() { return levelLitres; }
    public void setLevelLitres(BigDecimal levelLitres) { this.levelLitres = levelLitres; }
    public BigDecimal getConsumptionLitres() { return consumptionLitres; }
    public void setConsumptionLitres(BigDecimal consumptionLitres) { this.consumptionLitres = consumptionLitres; }
    public BigDecimal getMunicipalSupplyLitres() { return municipalSupplyLitres; }
    public void setMunicipalSupplyLitres(BigDecimal municipalSupplyLitres) { this.municipalSupplyLitres = municipalSupplyLitres; }
    public BigDecimal getTankerSupplyLitres() { return tankerSupplyLitres; }
    public void setTankerSupplyLitres(BigDecimal tankerSupplyLitres) { this.tankerSupplyLitres = tankerSupplyLitres; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
