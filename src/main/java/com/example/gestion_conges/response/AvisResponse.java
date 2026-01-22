package com.example.gestion_conges.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AvisResponse {
    private int note;
    private String message;
    private String nomUser;
}
