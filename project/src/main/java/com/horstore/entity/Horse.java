package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;


import java.math.BigDecimal;

import org.hibernate.annotations.BatchSize;


import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Horses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Horse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer age;

    private String color;

    private Double height;

    private BigDecimal price;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "breed_id")
    private HorseBreed breed;

    @ManyToOne
    @JoinColumn(name = "gender_id")
    private HorseGender gender;

    @ManyToOne
    @JoinColumn(name = "discipline_id")
    private HorseDiscipline discipline;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private HorseType type;

    @ManyToOne
    @JoinColumn(name = "status_id")
    private HorseStatus status;

    @ManyToOne
    @JoinColumn(name = "stable_id")
    private Stable stable;

    @Transient
    private boolean isInWishlist;

    @BatchSize(size = 10)
    @OneToMany(mappedBy = "horse", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<HorseImage> images;
}
