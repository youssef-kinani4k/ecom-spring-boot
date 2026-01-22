package com.example.gestion_conges.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LigneCommandResponse {
    private String nomProduct;
    private float prix ;
    private long quantiter;
    private String image;

}
