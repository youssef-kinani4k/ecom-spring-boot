package com.example.gestion_conges.Controlleur;


import com.example.gestion_conges.request.AvisRequest;
import com.example.gestion_conges.response.AvisResponse;
import com.example.gestion_conges.service.AvisService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvisControlleur {

    final private AvisService avisService;

    public  AvisControlleur ( AvisService avisService){
        this.avisService=avisService;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("api/add-avis")
    public ResponseEntity<AvisResponse> addAvis(AvisRequest avisRequest){
        return ResponseEntity.ok(avisService.ajouterAvis(avisRequest));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PutMapping("api/modifier-avis")
    public ResponseEntity<AvisResponse> modifierAvis(AvisRequest avisRequest){
        return ResponseEntity.ok(avisService.modifierAvis(avisRequest));
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PutMapping("api/supprimer-avis")
    public ResponseEntity<String> supprimerAvis(AvisRequest avisRequest){
        return ResponseEntity.ok(avisService.supprimerAvis(avisRequest));
    }



}

