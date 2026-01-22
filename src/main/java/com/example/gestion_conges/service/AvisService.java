package com.example.gestion_conges.service;

import com.example.gestion_conges.model.*;
import com.example.gestion_conges.repo.AvisRepository;
import com.example.gestion_conges.repo.ProductReopository;
import com.example.gestion_conges.repo.UserRepository;
import com.example.gestion_conges.request.AvisRequest;
import com.example.gestion_conges.response.AvisResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AvisService {

    private final AvisRepository avisRepository;
    private final ProductReopository productReopository;
    private final UserRepository userRepository;

    public AvisService(AvisRepository avisRepository,ProductReopository productReopository,UserRepository userRepository){
        this.avisRepository=avisRepository;
        this.productReopository=productReopository;
        this.userRepository=userRepository;
    }

    public AvisResponse ajouterAvis(AvisRequest input){
        var auth = SecurityContextHolder.getContext().getAuthentication();
        User user=new User();


        if(auth != null && auth.getPrincipal() instanceof UserDetails userDetails){
            user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow(()->new RuntimeException("user n'exist pas"));
        }
        else{
            throw  new RuntimeException("user n'est pas auth");
        }


        Product product =productReopository.findById(input.getIdProduct()).orElseThrow(()->new RuntimeException("product n'exist pas"));
        List<LigneCommande> ligneCommandes = product.getLigneCommandes();
        boolean dejaCommnder = dejaCommander(ligneCommandes,product,user);
        if(!dejaCommnder) throw new RuntimeException("vous avez pas le droit de evaluez un produit jamais utiliser");
        Optional<Avis> optionalAvis = avisRepository.findByUserAndProduct(user,product);
        if(optionalAvis.isPresent()) throw new RuntimeException("vous avez pas le droit de donner plus qu'un avis sur le meme produit");

        Avis avis=new Avis(input.getNote(),input.getMessage(),user,product);


        avis=avisRepository.save(avis);


        return new AvisResponse(avis.getNote(),avis.getMessage(),avis.getUser().getNomComplet());
    }

    public String supprimerAvis(AvisRequest input){
        var auth = SecurityContextHolder.getContext().getAuthentication();
        User user = new User();
        Product product =productReopository.findById(input.getIdProduct()).orElseThrow(()->new RuntimeException("Prrduit n'exist pas"));
        if (auth != null && auth.getPrincipal() instanceof  UserDetails userDetails){
            user =userRepository.findByUsername(userDetails.getUsername()).orElseThrow(()->new RuntimeException("user n'exist pas"));
        }
        else throw new RuntimeException("user n'est pas authentifie");



        Avis avis = avisRepository.findByUserAndProduct(user,product).orElseThrow(()->new RuntimeException("user ne fais aucun  avis  pour ce produit"));

        avisRepository.delete(avis);
        return "Avis supprimer par succes";
    }

    public boolean dejaCommander(List<LigneCommande> ligneCommandes,Product product,User user){
        boolean dejaCommander=false;
        for(LigneCommande ligneCommande : ligneCommandes ){
            if(dejaCommander)break;
            if(ligneCommande.getProduct().equals(product)){
                Commande commande = ligneCommande.getCommande();
                dejaCommander=user.equals(commande.getUser()) && commande.getStatusCommande()==StatusCommande.LIVRE;

            }
        }
        return dejaCommander;
    }




    public Map<Long,Double> scoreAllProduct(List<Product> products){
        Map<Long,Double> scores=new HashMap<>();
        for(Product product : products){
            double score =scoreProduct(product);
            scores.put(product.getId(),score);
        }

        return scores;
    }


    public double scoreProduct(Product product) {
        return product.getAvis().stream().mapToDouble(Avis::getNote).average().orElse(-1);
    }

    public  List<AvisResponse> avisPerProduct(long idProduct) {
        Product product = productReopository.findById(idProduct).orElseThrow(()->new RuntimeException("product n'exist pas"));
        List<Avis> avis = product.getAvis();
        List<AvisResponse> avisResponses = new ArrayList<>();
        for (Avis a : avis){
            AvisResponse avisResponse = new AvisResponse(a.getNote(),a.getMessage(),a.getUser().getNomComplet());
            avisResponses.add(avisResponse);
        }
        return avisResponses;

    }

    public AvisResponse modifierAvis(AvisRequest input){

        var auth = SecurityContextHolder.getContext().getAuthentication();
        User user = new User();
        Product product =productReopository.findById(input.getIdProduct()).orElseThrow(()->new RuntimeException("Prrduit n'exist pas"));
        if (auth != null && auth.getPrincipal() instanceof  UserDetails userDetails){
            user =userRepository.findByUsername(userDetails.getUsername()).orElseThrow(()->new RuntimeException("user n'exist pas"));
        }
        else throw new RuntimeException("user n'est pas authentifie");



        Avis avis = avisRepository.findByUserAndProduct(user,product).orElseThrow(()->new RuntimeException("user ne fais aucun  avis  pour ce produit"));

        avis.setNote(input.getNote());
        avis.setMessage(input.getMessage() == null ? "" : input.getMessage());
        avis=avisRepository.save(avis);
        return new AvisResponse(avis.getNote(),avis.getMessage(),avis.getUser().getNomComplet());

    }

    public AvisResponse avisPersonnel(long idProduct,String email){
        Product product = productReopository.findById(idProduct).orElseThrow(()->new RuntimeException("product n'exist pas"));
        User user =userRepository.findByUsername(email).orElseThrow(()->new RuntimeException("user n'exist pas"));

        try {
            Avis avis = avisRepository.findByUserAndProduct(user,product).orElseThrow(()-> new RuntimeException("avis n'exist pas"));
            return new AvisResponse(avis.getNote(),avis.getMessage(),avis.getUser().getNomComplet());
        } catch (Exception e) {
            return null;
        }

    }
}
