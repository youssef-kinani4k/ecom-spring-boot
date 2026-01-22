package com.example.gestion_conges.Controlleur;

import com.example.gestion_conges.request.LigneCommandeRequest;
import com.example.gestion_conges.response.CommandeDetail;
import com.example.gestion_conges.response.CommandeResponse;
import com.example.gestion_conges.service.CommandeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommandeControlleur {
    final private CommandeService commandeService;

    public  CommandeControlleur(CommandeService commandeService){
        this.commandeService=commandeService;
    }


    @PreAuthorize("hasRole('ADMIN') or hasRole('ADMIN')")
    @GetMapping("api/commandes/")
    public ResponseEntity<List<CommandeResponse>> allCommande(String userName){
        return ResponseEntity.ok(commandeService.allCommandePerUser(userName));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("api/commander/")
    public ResponseEntity<CommandeDetail> creeCommande(List<LigneCommandeRequest> commande){
        return ResponseEntity.ok(commandeService.ajouterCommande(commande));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('ADMIN')")
    @GetMapping("api/commande/detail/{id}")
    public ResponseEntity<CommandeDetail> detailCommand(@PathVariable long id){
        return ResponseEntity.ok(commandeService.detailCommandeByid(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("api/commande/annuler/{id}")
    public ResponseEntity<CommandeDetail> annulerCommande(@PathVariable long id){
        return ResponseEntity.ok(commandeService.annulerCommande(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("api/commande/activer/{id}")
    public ResponseEntity<CommandeDetail> activerCommande(@PathVariable long id){
        return ResponseEntity.ok(commandeService.reactiverCommande(id));
    }




}
