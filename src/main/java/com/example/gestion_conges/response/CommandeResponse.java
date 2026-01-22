package com.example.gestion_conges.response;


import com.example.gestion_conges.model.StatusCommande;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommandeResponse {
    private long id;
    private StatusCommande statusCommande;
    private float totale;
    private LocalDateTime date;
}
