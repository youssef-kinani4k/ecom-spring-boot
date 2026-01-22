package com.example.gestion_conges.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false)
    private String nomProduit;
    private String description;
    @Column(nullable = false)
    private float prix;
    @Column(nullable = false)
    private long stock;

    @ElementCollection(fetch = FetchType.LAZY)
    @Column
    private List<String> imageUrls;



    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    @OneToMany(fetch =FetchType.LAZY,mappedBy = "product")
    List<LigneCommande> ligneCommandes;

    @OneToMany(fetch = FetchType.LAZY , mappedBy = "product")
    List<Avis> avis;


    public Product(String nomProduit , String description , float prix, long stock , Categorie categorie){
        this.nomProduit=nomProduit;
        this.description=description;
        this.prix=prix;
        this.stock=stock;
        this.categorie=categorie;
    }
}
