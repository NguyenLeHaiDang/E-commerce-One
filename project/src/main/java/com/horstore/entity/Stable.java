package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Stables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String location;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}