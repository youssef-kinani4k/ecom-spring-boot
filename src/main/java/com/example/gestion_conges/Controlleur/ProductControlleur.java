package com.example.gestion_conges.Controlleur;


import com.example.gestion_conges.model.Categorie;
import com.example.gestion_conges.model.Product;
import com.example.gestion_conges.request.AjouteProductRequest;
import com.example.gestion_conges.response.ProductDetail;
import com.example.gestion_conges.response.ProductResponse;
import com.example.gestion_conges.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ProductControlleur {

    private final ProductService productService;

    public ProductControlleur(ProductService productService){
        this.productService=productService;
    }
    @PreAuthorize("hasRole('ADMIN') or hasRole('CLIENT')")
    @GetMapping("/api/products")
    public ResponseEntity<Map<String, List<ProductResponse>>>  allProducts(){
        return ResponseEntity.ok(productService.listProduit());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/admin/ajouter-products")
    public ResponseEntity<ProductResponse>  ajouterProduct(AjouteProductRequest input){
        return ResponseEntity.ok(productService.ajouteProduct(input));
    }


    @PreAuthorize("hasRole('ADMIN') or hasRole('CLIENT')")
    @GetMapping("/api/products/detail/{id}")
    public ResponseEntity<ProductDetail>  detailProduit(@PathVariable long id){
        return ResponseEntity.ok(productService.detailProduit(id));
    }





    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/admin/modifier-products/{id}")
    public ResponseEntity<ProductDetail>  modifierProduct(AjouteProductRequest input, @PathVariable long id){
        return ResponseEntity.ok(productService.modifierProduit(input,id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/admin/supprimer-products/{id}")
    public ResponseEntity<String>  supprimerProduct(@PathVariable long id){
        productService.supprimerProduit(id);
        return ResponseEntity.ok("produit est supprimer");
    }

}
