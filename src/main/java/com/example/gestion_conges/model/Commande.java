package com.example.gestion_conges.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table
@NoArgsConstructor
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private LocalDateTime dateCommande;

    private LocalDateTime dateModif;

    @Enumerated(EnumType.STRING)
    private StatusCommande statusCommande;
    private float total;

    @ManyToOne
    @JoinColumn(name = "user_id" ,nullable = false)
    private User user;

    @OneToMany(mappedBy = "commande")
    private List<LigneCommande> ligneCommandes;



}
