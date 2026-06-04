package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "utility_meters")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UtilityMeter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "old_electricity", nullable = false)
    private Integer oldElectricity;

    @Column(name = "new_electricity", nullable = false)
    private Integer newElectricity;

    @Column(name = "old_water", nullable = false)
    private Integer oldWater;

    @Column(name = "new_water", nullable = false)
    private Integer newWater;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;
}