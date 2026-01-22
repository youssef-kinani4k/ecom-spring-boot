package com.example.gestion_conges.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetail {
    private long id;
    private boolean dejaCommander;
    private AvisResponse avisPresonnel;
    private String nomProduit;
    private String description;
    private float prix;
    private long stock;
    private double note;
    private List<AvisResponse> avis;
    private List<String> imageUrls;
    private String categorie;



}
