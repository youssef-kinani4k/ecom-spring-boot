package com.example.gestion_conges.response;


import com.example.gestion_conges.model.StatusCommande;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommandeDetail {
    private LocalDateTime dateCommande;
    private float total;
    private List<LigneCommandResponse> ligneCommandResponses;
    private StatusCommande statusCommande;
}
