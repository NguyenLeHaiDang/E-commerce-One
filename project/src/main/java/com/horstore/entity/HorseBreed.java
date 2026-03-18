package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Horse_Breeds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorseBreed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String origin;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;
}