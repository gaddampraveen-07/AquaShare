package com.aquashare.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "water_consumption_records")
public class WaterConsumptionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tank_id")
    private WaterTank tank;

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "consumed_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal consumedLitres;

    @Column(name = "hourly_rate_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal hourlyRateLitres;

    @Column(name = "municipal_input_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal municipalInputLitres = BigDecimal.ZERO;

    @Column(name = "tanker_input_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal tankerInputLitres = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public WaterTank getTank() { return tank; }
    public void setTank(WaterTank tank) { this.tank = tank; }
    public Instant getPeriodStart() { return periodStart; }
    public void setPeriodStart(Instant periodStart) { this.periodStart = periodStart; }
    public Instant getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(Instant periodEnd) { this.periodEnd = periodEnd; }
    public BigDecimal getConsumedLitres() { return consumedLitres; }
    public void setConsumedLitres(BigDecimal consumedLitres) { this.consumedLitres = consumedLitres; }
    public BigDecimal getHourlyRateLitres() { return hourlyRateLitres; }
    public void setHourlyRateLitres(BigDecimal hourlyRateLitres) { this.hourlyRateLitres = hourlyRateLitres; }
    public BigDecimal getMunicipalInputLitres() { return municipalInputLitres; }
    public void setMunicipalInputLitres(BigDecimal municipalInputLitres) { this.municipalInputLitres = municipalInputLitres; }
    public BigDecimal getTankerInputLitres() { return tankerInputLitres; }
    public void setTankerInputLitres(BigDecimal tankerInputLitres) { this.tankerInputLitres = tankerInputLitres; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
