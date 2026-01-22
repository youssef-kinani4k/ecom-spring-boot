package com.example.gestion_conges.model;


import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table
@EqualsAndHashCode(onlyExplicitlyIncluded = true) //pour group by
public class Categorie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include //pour group by
    private long id;
    @Column(nullable = false)
    private String nom;
    private String description;
}
