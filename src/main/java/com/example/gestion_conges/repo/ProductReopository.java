package com.example.gestion_conges.repo;

import com.example.gestion_conges.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductReopository extends JpaRepository<Product,Long> {

}
