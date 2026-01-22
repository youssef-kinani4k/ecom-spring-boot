package com.example.gestion_conges.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Entity
@Table()
public class User implements UserDetails {
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private long id;

 private String nomComplet;

 @Column(unique = true, nullable = false)
 private String username; //email champs

 @Column(nullable = false)
 private String password;

 @Column(nullable = true)
 private String validationCode;
 private LocalDateTime validationCodeExpire;
 private boolean enabled;


 @ManyToMany(fetch = FetchType.EAGER) //charge les donner immediatement @ManyToMany(fetch = FetchType.LAZY) contraire
 private List<Role> roles = new ArrayList<>();


 @OneToMany(mappedBy = "user")
 private List<Commande> commandes;



 @Override
 public Collection<? extends GrantedAuthority> getAuthorities() {
  return this.roles.stream()
          .map(role -> new SimpleGrantedAuthority(role.getAuthority())) // Utilise la méthode getAuthority() de votre Role
          .collect(Collectors.toList());
 }


 public User(String username, String password, String nomComplet) {
  this.username = username;
  this.password = password;
  this.nomComplet = nomComplet;
 }

 public User() {
 }


 @Override
 public boolean isAccountNonExpired() {
  return true;
 }

 @Override
 public boolean isAccountNonLocked() {
  return true;
 }

 @Override
 public boolean isCredentialsNonExpired() {
  return true;
 }

}
