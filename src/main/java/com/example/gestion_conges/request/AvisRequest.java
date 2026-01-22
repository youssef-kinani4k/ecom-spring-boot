package com.example.gestion_conges.request;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AvisRequest {
    private int note;
    private String message;
    private long idProduct;
}
