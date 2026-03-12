package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Horse_Status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorseStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
}
