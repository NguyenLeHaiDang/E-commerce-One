package com.horstore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Horse_Disciplines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorseDiscipline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String description;
}
