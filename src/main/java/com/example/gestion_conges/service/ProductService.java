package com.example.gestion_conges.service;


import com.example.gestion_conges.model.*;
import com.example.gestion_conges.repo.CategorieRepository;
import com.example.gestion_conges.repo.ProductReopository;
import com.example.gestion_conges.repo.UserRepository;
import com.example.gestion_conges.request.AjouteProductRequest;
import com.example.gestion_conges.response.ProductDetail;
import com.example.gestion_conges.response.ProductResponse;
import com.example.gestion_conges.util.FileClean;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductReopository productReopository;
    private final CategorieRepository categorieRepository;
    private final UserRepository userRepository;
    private final AvisService avisService;
    private final String repImages = "Images/";

    public ProductService(ProductReopository productReopository,CategorieRepository categorieRepository,UserRepository userRepository,AvisService avisService){

        this.productReopository=productReopository;
        this.categorieRepository=categorieRepository;
        this.userRepository=userRepository;
        this.avisService=avisService;

        File dir=new File(repImages);
        if(!dir.exists()){
            dir.mkdir();
        }
    }

    public ProductResponse ajouteProduct(AjouteProductRequest input){
        List<String> imageUrl = stockeImage(input.getImages());

        Categorie categorie = categorieRepository.findByNom(input.getCategorie())
                .orElseThrow(() -> new RuntimeException("Categorie non trouve"));

        Product product = new Product();
        product.setCategorie(categorie);
        product.setNomProduit(input.getNomProduit());
        product.setDescription(input.getDescription());
        product.setPrix(input.getPrix());
        product.setStock(input.getStock());
        product.setImageUrls(imageUrl);


        product=productReopository.save(product);
        String image = product.getImageUrls().isEmpty() ? "" : product.getImageUrls().getFirst();
        ProductResponse productResponse = new ProductResponse(product.getId(),-1,product.getNomProduit(),input.getCategorie(),product.getPrix(),product.getStock(),image);


        return productResponse;

    }

    public Map<String,List<ProductResponse>> listProduit(){
        List<Product> products = productReopository.findAll();

        Map<Long,Double> scores=avisService.scoreAllProduct(products);



        Map<String,List<ProductResponse>> groupByCategorie = products
                                                                    .stream()
                .map(product ->new ProductResponse(product.getId(),scores.get(product.getId()),product.getNomProduit(),product.getCategorie().getNom(),product.getPrix(),product.getStock(),product.getImageUrls().isEmpty() ? "" : product.getImageUrls().getFirst()))
                                                                    .collect(Collectors.groupingBy(ProductResponse::getCategorie));//pour group by il faut ajouter la definition de equals pour group by categorie et hashCode de objet -on peut utiliser lombok- voir la class Categorie
        return groupByCategorie;
    }


    public ProductDetail modifierProduit(AjouteProductRequest input,long id){
        Product product = productReopository.findById(id).orElseThrow(()->new RuntimeException("product modifier not found"));
        if(input.getNomProduit() != null) product.setNomProduit(input.getNomProduit());
        if(input.getPrix() != null) product.setPrix(input.getPrix());
        if(input.getStock() != null) product.setStock(input.getStock());
        if(input.getDescription() != null) product.setDescription(input.getDescription());
        if(input.getCategorie() != null) {
            Categorie categorie = categorieRepository.findByNom(input.getCategorie()).orElseThrow(()-> new RuntimeException("Categorie n'est pas trouve update"));
            product.setCategorie(categorie);
        }

        if(input.getImages() != null) {
            List<String> urlImagesAncienne =product.getImageUrls();
            supprimerImage(urlImagesAncienne);
            List<String> nouveauImage = stockeImage(input.getImages());
            product.setImageUrls(nouveauImage);
        }


        product=productReopository.save(product);
        ProductDetail productDetail = new ProductDetail();
        productDetail.setId(product.getId());
        productDetail.setDejaCommander(false);
        productDetail.setNomProduit(product.getNomProduit());
        productDetail.setCategorie(product.getCategorie().getNom());
        productDetail.setDescription(product.getDescription());
        productDetail.setPrix(product.getPrix());
        productDetail.setStock(product.getStock());
        productDetail.setImageUrls(product.getImageUrls());

        return productDetail;
    }

    public ProductDetail  detailProduit(long id){

        var auth = SecurityContextHolder.getContext().getAuthentication();
        User user =new User();
        if(auth != null && auth.getPrincipal() instanceof UserDetails userDetails){
            user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow(()->new RuntimeException("user 'exist pas"));
        }
        else{
            throw new RuntimeException("User n'est pas auth");
        }

        Product product = productReopository.findById(id).orElseThrow(()->new RuntimeException("product n'exist pas"));
        ProductDetail productDetail=new ProductDetail();


        List<LigneCommande> ligneCommandes=product.getLigneCommandes();
        boolean dejaCommander = avisService.dejaCommander(ligneCommandes,product,user);


        productDetail.setId(product.getId());
        productDetail.setDejaCommander(dejaCommander);
        productDetail.setNomProduit(product.getNomProduit());
        productDetail.setCategorie(product.getCategorie().getNom());
        productDetail.setDescription(product.getDescription());
        productDetail.setPrix(product.getPrix());
        productDetail.setStock(product.getStock());
        productDetail.setImageUrls(product.getImageUrls());
        productDetail.setNote(avisService.scoreProduct(product));
        productDetail.setAvis(avisService.avisPerProduct(id));
        productDetail.setAvisPresonnel(avisService.avisPersonnel(id,user.getUsername()));



        return productDetail;
    }

    public void supprimerProduit(long id){
        Product product = productReopository.findById(id).orElseThrow(()->new RuntimeException("produit not found"));
        if(product.getImageUrls() != null && !product.getImageUrls().isEmpty()){
            supprimerImage(product.getImageUrls());
        }

        productReopository.delete(product);
    }

    private List<String> stockeImage(List<MultipartFile> images){
        List<String> imageUrl = new ArrayList<>();
        for(MultipartFile image : images){
            if(!image.isEmpty()){
                try {
                    Set<String> extention = Set.of("webp", "png", "jpeg", "jpg");
                    Optional<String> optionalFilePath =  FileClean.sanitizeAndValidateFileName(image.getOriginalFilename(),extention,200);
                    if(optionalFilePath.isEmpty()){
                        throw  new RuntimeException("Extension non autorise");
                    }
                    else {
                        String filePath= repImages + optionalFilePath.get();
                        File dest = new File(filePath);
                        image.transferTo(dest);
                        imageUrl.add("/"+filePath);
                    }

                }
                catch (IOException e){
                    throw new RuntimeException("eror stocker image" + e.getMessage());
                }
            }
        }

        return imageUrl;
    }

    private void supprimerImage(List<String> imgUrl){
        for(String image : imgUrl){
            String path = image.startsWith("/") ? image.substring(1) : image;
            File img = new File(path);
            if(img.exists()) img.delete();
        }

    }





}
