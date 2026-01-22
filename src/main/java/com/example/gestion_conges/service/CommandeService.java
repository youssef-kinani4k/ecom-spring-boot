package com.example.gestion_conges.service;

import com.example.gestion_conges.model.*;
import com.example.gestion_conges.repo.CommandeRepository;
import com.example.gestion_conges.repo.LigneCommandeRepository;
import com.example.gestion_conges.repo.ProductReopository;
import com.example.gestion_conges.repo.UserRepository;
import com.example.gestion_conges.request.LigneCommandeRequest;
import com.example.gestion_conges.response.CommandeDetail;
import com.example.gestion_conges.response.CommandeResponse;
import com.example.gestion_conges.response.LigneCommandResponse;
import jakarta.transaction.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommandeService {

    private final ProductReopository productReopository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final CommandeRepository commandeRepository;
    private final UserRepository userRepository;

    public CommandeService(ProductReopository productReopository,
                           LigneCommandeRepository ligneCommandeRepository,
                           CommandeRepository commandeRepository,
                           UserRepository userRepository) {
        this.commandeRepository = commandeRepository;
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.productReopository = productReopository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CommandeDetail ajouterCommande(List<LigneCommandeRequest> commandes) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        float total = 0;
        User user;

        //1
        if (auth != null && auth.getPrincipal() instanceof UserDetails userDetails) {
            String email = userDetails.getUsername();
            user = userRepository.findByUsername(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur inexistant"));
        } else {
            throw new RuntimeException("Utilisateur non authentifié");
        }
        //2 on peut utiliser ou lieu de 1 plus propre
        //if (auth == null || !(auth.getPrincipal() instanceof UserDetails userDetails)) {
        //    throw new RuntimeException("Utilisateur non authentifié");
        //}

        //String email = userDetails.getUsername();
        //User user = userRepository.findByEmail(email) // <-- à adapter si c’est `username`
        //        .orElseThrow(() -> new RuntimeException("Utilisateur inexistant"));

        Commande commande = new Commande();
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatusCommande(StatusCommande.ATTENTE);
        commande.setUser(user);

        commande = commandeRepository.save(commande); // sauvegarde initiale pour obtenir l'id
        List<LigneCommandResponse> ligneCommandResponses = new ArrayList<>();

        for (LigneCommandeRequest ligneCommandeRequest : commandes) {
            Product product = productReopository.findById(ligneCommandeRequest.getIdProduct())
                    .orElseThrow(() -> new RuntimeException("Produit introuvable"));
            if(product.getStock() < ligneCommandeRequest.getQuantite()) throw  new RuntimeException("stock n'exist pas");

            product.setStock(product.getStock() - ligneCommandeRequest.getQuantite());
            productReopository.save(product);

            total += product.getPrix() * ligneCommandeRequest.getQuantite();

            LigneCommande ligneCommande = new LigneCommande();
            ligneCommande.setCommande(commande);
            ligneCommande.setProduct(product);
            ligneCommande.setQuantite(ligneCommandeRequest.getQuantite());
            ligneCommande.setPrixUnitaire(product.getPrix());

            ligneCommande = ligneCommandeRepository.save(ligneCommande);

            String image1 = ligneCommande.getProduct().getImageUrls().isEmpty() ? null:ligneCommande.getProduct().getImageUrls().getFirst();
            LigneCommandResponse ligneCommandResponse = new LigneCommandResponse(ligneCommande.getProduct().getNomProduit(),ligneCommande.getPrixUnitaire(),ligneCommande.getQuantite(),image1);
            ligneCommandResponses.add(ligneCommandResponse);
        }

        commande.setTotal(total);
        commande = commandeRepository.save(commande);

        // Remarque importante :
        // On pourrait utiliser `cascade = CascadeType.ALL` dans l'entité Commande
        // pour que la sauvegarde de la commande sauvegarde automatiquement ses lignes,
        // ce qui permettrait de n'utiliser qu'un seul save().

        return new CommandeDetail(commande.getDateCommande(),commande.getTotal(),ligneCommandResponses,commande.getStatusCommande());
    }

    @Transactional
    public CommandeDetail annulerCommande(long idCommande){
        Commande commande = commandeRepository.findById(idCommande)
                .orElseThrow(()->new RuntimeException("commander n'exist pas"));

        if (commande.getStatusCommande() == StatusCommande.ANNULER) throw new RuntimeException("commande deja annuler ");
        else if (commande.getStatusCommande() != StatusCommande.ATTENTE) throw new RuntimeException("commande deja EXPEDIE ou livrer");

        List<LigneCommande> ligneCommandes = commande.getLigneCommandes();
        List<LigneCommandResponse> ligneCommandResponses=new ArrayList<>();
        for(LigneCommande ligneCommande : ligneCommandes){
            Product product=ligneCommande.getProduct();
            product.setStock(product.getStock()+ligneCommande.getQuantite());
            productReopository.save(product);

            String image1 = ligneCommande.getProduct().getImageUrls().isEmpty() ? null:ligneCommande.getProduct().getImageUrls().getFirst();
            LigneCommandResponse ligneCommandResponse = new LigneCommandResponse(ligneCommande.getProduct().getNomProduit(),ligneCommande.getPrixUnitaire(),ligneCommande.getQuantite(),image1);
            ligneCommandResponses.add(ligneCommandResponse);
        }

        commande.setStatusCommande(StatusCommande.ANNULER);
        commande.setDateModif(LocalDateTime.now());
        commande=commandeRepository.save(commande);

        return new CommandeDetail(commande.getDateCommande(),commande.getTotal(),ligneCommandResponses,commande.getStatusCommande());
    }

    public CommandeDetail reactiverCommande(long idCommande){
        Commande commande = commandeRepository.findById(idCommande)
                .orElseThrow(()->new RuntimeException("commander n'exist pas"));

        if (commande.getStatusCommande() != StatusCommande.ANNULER ) throw new RuntimeException("on peut pas activer un commande n'est pas annuler");

        List<LigneCommande> ligneCommandes = commande.getLigneCommandes();
        List<LigneCommandResponse> ligneCommandResponses=new ArrayList<>();
        for(LigneCommande ligneCommande : ligneCommandes){
            Product product=ligneCommande.getProduct();
            if(product.getStock() < ligneCommande.getQuantite()) throw  new RuntimeException("stock n'exist pas");
            product.setStock(product.getStock() - ligneCommande.getQuantite());
            productReopository.save(product);

            String image1 = ligneCommande.getProduct().getImageUrls().isEmpty() ? null:ligneCommande.getProduct().getImageUrls().getFirst();
            LigneCommandResponse ligneCommandResponse = new LigneCommandResponse(ligneCommande.getProduct().getNomProduit(),ligneCommande.getPrixUnitaire(),ligneCommande.getQuantite(),image1);
            ligneCommandResponses.add(ligneCommandResponse);
        }

        commande.setStatusCommande(StatusCommande.ATTENTE);
        commande.setDateModif(LocalDateTime.now());
        commande=commandeRepository.save(commande);

        return new CommandeDetail(commande.getDateCommande(),commande.getTotal(),ligneCommandResponses,commande.getStatusCommande());
    }

    public List<CommandeResponse> allCommandePerUser(String username){
        User user = userRepository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("user not found"));
        List<Commande> commandes=user.getCommandes();
        List<CommandeResponse> commandeResponses=new ArrayList<>();
        for(Commande commande : commandes){
            commandeResponses.add(new CommandeResponse(commande.getId(),commande.getStatusCommande(),commande.getTotal(),commande.getDateCommande()));
        }
        return commandeResponses ;
    }


    public CommandeDetail detailCommandeByid(long id){
        Commande commande = commandeRepository.findById(id).orElseThrow(()->new RuntimeException("commande n'exist pas"));
        List<LigneCommande> ligneCommandes = commande.getLigneCommandes();
        List<LigneCommandResponse> ligneCommandResponses=new ArrayList<>();
        for(LigneCommande ligneCommande : ligneCommandes){
            String image1 = ligneCommande.getProduct().getImageUrls().isEmpty() ? null:ligneCommande.getProduct().getImageUrls().getFirst();
            LigneCommandResponse ligneCommandResponse = new LigneCommandResponse(ligneCommande.getProduct().getNomProduit(),ligneCommande.getPrixUnitaire(),ligneCommande.getQuantite(),image1);
            ligneCommandResponses.add(ligneCommandResponse);
        }
        return new CommandeDetail(commande.getDateCommande(),commande.getTotal(),ligneCommandResponses,commande.getStatusCommande());
    }




}
