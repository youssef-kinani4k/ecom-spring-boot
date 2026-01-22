package com.example.gestion_conges.repo;

import com.example.gestion_conges.model.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande,Long> {

}
