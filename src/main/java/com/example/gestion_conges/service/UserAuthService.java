package com.example.gestion_conges.service;

import com.example.gestion_conges.model.Role;
import com.example.gestion_conges.repo.RoleRepository;
import com.example.gestion_conges.request.SigninRequest;
import com.example.gestion_conges.request.SignupRequest;
import com.example.gestion_conges.model.User;
import com.example.gestion_conges.repo.UserRepository;
import com.example.gestion_conges.request.VerifyRequest;
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;


@Service
public class UserAuthService  {

    public final UserRepository userRepository;
    public final RoleRepository roleRepository;
    public final EmailService emailService;
    public final AuthenticationManager authenticationManager;
    public final PasswordEncoder passwordEncoder;

    public UserAuthService(UserRepository userRepository,RoleRepository roleRepository,EmailService emailService,AuthenticationManager authenticationManager,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.roleRepository=roleRepository;
        this.emailService=emailService;
        this.authenticationManager=authenticationManager;
        this.passwordEncoder=passwordEncoder;
    }



    public User signin(SigninRequest input){
        User user = this.userRepository.findByUsername(input.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("email ou mots de pass incorrect"));

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );
        return user;
    }

    public User signup(SignupRequest input){
        Role role = roleRepository.findByName("ROLE_CLIENT")
                .orElseThrow(()->new RuntimeException("Role not found"));
        User user = new User(input.getEmail(),passwordEncoder.encode(input.getPassword()),input.getNomComplet());
        user.setEnabled(false);
        user.getRoles().add(role);
        user.setValidationCode(genrateValidationCode());
        user.setValidationCodeExpire(LocalDateTime.now().plusMinutes(30));
        sendVerificationEmail(user);
        return userRepository.save(user);
    }

    public void verifyUser(VerifyRequest input){
        Optional<User> optionalUser = userRepository.findByUsername(input.getEmail());
        if(optionalUser.isPresent()){
            User user = optionalUser.get();
            if(user.getValidationCodeExpire().isBefore(LocalDateTime.now())){
                throw  new RuntimeException("code de verification expirer");
            }
            if(user.getValidationCode().equals(input.getVerificationCode())) {
                user.setEnabled(true);
                user.setValidationCode(null);
                user.setValidationCodeExpire(null);
                userRepository.save(user);
            }
            else{
                throw new RuntimeException("code invalide");
            }
        }
        else{
            throw new RuntimeException("User not found");
        }
    }

    public  void sendVerificationEmail(User user){
        String subject = "account verification";
        String verificationCode = "Verification Code : " + user.getValidationCode();
        String body ="<html>"
                + "<body style=\"font-family: Arial, sans-serif;\">"
                + "<div style=\"background-color: #f5f5f5; padding: 20px;\">"
                + "<h2 style=\"color: #333;\">Welcome to our app!</h2>"
                + "<p style=\"font-size: 16px;\">Please enter the verification code below to continue:</p>"
                + "<div style=\"background-color: #fff; padding: 20px; border-radius: 5px; box-shadow: 0 0 10px rgba(0,0,0,0.1);\">"
                + "<h3 style=\"color: #333;\">Verification Code:</h3>"
                + "<p style=\"font-size: 18px; font-weight: bold; color: #007bff;\">" + verificationCode + "</p>"
                + "</div>"
                + "</div>"
                + "</body>"
                + "</html>";
        try {
            emailService.sendVerificationCode(user.getUsername(),subject,body);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public void resendVerificationCode(String email){
        Optional<User> optionalUser = userRepository.findByUsername(email);
        if(optionalUser.isPresent()) {
            User user=optionalUser.get();
            if(user.isEnabled()){
                throw new  RuntimeException("compte deja verifier");
            }
            user.setValidationCode(genrateValidationCode());
            user.setValidationCodeExpire(LocalDateTime.now().minusHours(1));
            sendVerificationEmail(user);
            userRepository.save(user);
        }
        else{
            throw new RuntimeException("User non exist");
        }
    }

    

    public String genrateValidationCode(){
        Random random = new Random();
        int code = random.nextInt(900000)+100000;
        return String.valueOf(code);
    }

}
