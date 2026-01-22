package com.example.gestion_conges.config;

import com.example.gestion_conges.model.Role;
import com.example.gestion_conges.model.User;
import com.example.gestion_conges.repo.RoleRepository;
import com.example.gestion_conges.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    public final PasswordEncoder passwordEncoder;


    public DataInitializer(RoleRepository roleRepository , UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder=passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            roleRepository.save(new Role("ROLE_ADMIN"));
        }
        if (roleRepository.findByName("ROLE_CLIENT").isEmpty()) {
            roleRepository.save(new Role("ROLE_CLIENT"));
        }
        if (roleRepository.findByName("ROLE_LIVREUR").isEmpty()) {
            roleRepository.save(new Role("ROLE_LIVREUR"));
        }
        Role role = roleRepository.findByName("ROLE_CLIENT")
                .orElseThrow(()->new RuntimeException("Role not found"));
        User user = new User("ff@gmail.com",passwordEncoder.encode("12345678"),"hassan");
        user.setEnabled(false);
        user.getRoles().add(role);
        user.setValidationCode("111111111111111");
        user.setValidationCodeExpire(LocalDateTime.now().plusMinutes(30));
        userRepository.save(user);
    }
}
