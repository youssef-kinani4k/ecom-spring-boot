package com.example.gestion_conges.repo;

import com.example.gestion_conges.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande,Long> {


}
