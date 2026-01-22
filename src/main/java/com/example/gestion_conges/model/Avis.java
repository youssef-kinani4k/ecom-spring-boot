package com.example.gestion_conges.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity

@NoArgsConstructor
@Getter
@Setter
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private int note;

    private String message;
    @ManyToOne
    private User user;

    @ManyToOne
    private Product product;

    public Avis(int note,String message, User user,Product product){
        this.note=note;
        this.message=message;
        this.user=user;
        this.product=product;
    }
}
