package com.example.gestion_conges.repo;

import com.example.gestion_conges.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie,Long> {
    Optional<Categorie> findByNom(String nom);
}
