package com.nimbleways.springboilerplate.entities;

import lombok.*;

import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "lead_time")
    private Integer leadTime;

    @Column(name = "available")
    private Integer available;

    @Column(name = "type")
    private String type;

    @Column(name = "name")
    private String name;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;

    public boolean hasAvailableStock() {
        return available != null && available > 0;
    }

    public boolean hasPositiveLeadTime() {
        return leadTime != null && leadTime > 0;
    }

    public void decrementAvailable() {
        this.available = this.available - 1;
    }

    public void markOutOfStock() {
        this.available = 0;
    }

    public boolean isWithinSeason(LocalDate currentDate) {
        return currentDate.isAfter(seasonStartDate) && currentDate.isBefore(seasonEndDate);
    }

    public boolean doesRestockExceedSeason(LocalDate currentDate) {
        return currentDate.plusDays(leadTime).isAfter(seasonEndDate);
    }

    public boolean isBeforeSeasonStart(LocalDate currentDate) {
        return seasonStartDate.isAfter(currentDate);
    }

    public boolean isNotExpiredOn(LocalDate currentDate) {
        return expiryDate.isAfter(currentDate);
    }
}
