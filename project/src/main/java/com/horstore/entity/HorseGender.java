package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Horse_Genders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorseGender {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
}
