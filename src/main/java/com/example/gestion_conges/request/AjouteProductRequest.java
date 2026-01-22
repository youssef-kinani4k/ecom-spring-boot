package com.example.gestion_conges.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
public class AjouteProductRequest {
    private String nomProduit;
    private String description;
    private Float prix;
    private Long stock;
    private String  categorie;
    private List<MultipartFile> images;

}
