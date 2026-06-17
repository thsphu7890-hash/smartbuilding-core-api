package edu.smartbuilding.core.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "utility_meters")
@Getter
@Setter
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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;
}