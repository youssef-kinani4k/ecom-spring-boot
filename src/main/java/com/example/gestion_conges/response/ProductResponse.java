package com.example.gestion_conges.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ProductResponse {

    private long id;
    private double note;
    private  String nomProduit;
    private String categorie;
    private float prix;
    private long stock;
    private String image;
}
