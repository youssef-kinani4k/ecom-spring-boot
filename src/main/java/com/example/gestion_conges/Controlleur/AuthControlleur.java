package com.example.gestion_conges.Controlleur;


import com.example.gestion_conges.model.Role;
import com.example.gestion_conges.model.User;
import com.example.gestion_conges.request.SigninRequest;
import com.example.gestion_conges.request.SignupRequest;
import com.example.gestion_conges.request.VerifyRequest;
import com.example.gestion_conges.service.JwtService;
import com.example.gestion_conges.service.UserAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RequestMapping("/api/auth")
@RestController
public class AuthControlleur {
    private final JwtService jwtService ;
    private final UserAuthService userAuthService;
    public AuthControlleur(JwtService jwtService, UserAuthService userAuthService){
        this.jwtService=jwtService;
        this.userAuthService=userAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String,Object>> login(@RequestBody SigninRequest input){
        try{
            User user = userAuthService.signin(input);
            HashMap<String,Object> claims = new HashMap<>();
            claims.put("roles", user.getRoles()
                    .stream()
                    .map(Role::getAuthority) // transforme Role en String
                    .collect(Collectors.toList()));

            String token = jwtService.generateToken(claims,user);
            return ResponseEntity.ok().body(Map.of("token",token,"active",user.isEnabled()));
        } catch (Exception e) {
            return  ResponseEntity.status(401).body(Map.of("message",e.getMessage()));
        }

    }

    @PostMapping("/signup")
    public ResponseEntity<User> registred (@RequestBody SignupRequest input){
        User user =userAuthService.signup(input);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/verifier-compte")
    public ResponseEntity<String> resend(@RequestBody VerifyRequest request){
        try {
            userAuthService.verifyUser(request);
            return ResponseEntity.ok("compte verifier");

        } catch (Exception e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<String> resend(@RequestBody String request){
        try {
            userAuthService.resendVerificationCode(request);
            return ResponseEntity.ok("code envoyer par mail");

        } catch (Exception e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}
