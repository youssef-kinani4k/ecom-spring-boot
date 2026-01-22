package com.example.gestion_conges.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LigneCommandeRequest {
    private long idProduct ;
    private int quantite;
}
