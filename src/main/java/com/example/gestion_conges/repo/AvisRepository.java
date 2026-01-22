package com.example.gestion_conges.repo;

import com.example.gestion_conges.model.Avis;
import com.example.gestion_conges.model.Product;
import com.example.gestion_conges.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AvisRepository extends JpaRepository<Avis,Long> {

    Optional<Avis> findByUserAndProduct(User user, Product product);
}
