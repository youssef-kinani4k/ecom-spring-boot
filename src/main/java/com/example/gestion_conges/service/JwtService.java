package com.example.gestion_conges.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {
    @Value("${securty.jwt.secret.key}")
    private String secretkey;

    @Value("${securty.jwt.experite.time}")
    private Long jwtExpiration;

    public Claims extractAllClaims(String token){
        return Jwts
                .parserBuilder()
                .setSigningKey(getSinInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Key getSinInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretkey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public<T> T extractClaim(String token , Function<Claims,T> claimResolver){
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    public String extractUserName(String token){
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractDateExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    public String buildToken(
            Map<String,Object> extraClaims,
            UserDetails userDetails,
            long expiration
    )
    {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSinInKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public String generateToken(Map<String,Object> extraClaims,UserDetails userDetails){
        return buildToken(extraClaims,userDetails,jwtExpiration);
    }

    public String generateToken(UserDetails userDetails){
        return buildToken(new HashMap<>(),userDetails,jwtExpiration);
    }

    public  boolean isTokenExpiration(String token){
        return extractDateExpiration(token).before(new Date());
    }

    public  boolean isValidToken(String token,UserDetails userDetails){
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpiration(token));
    }



}
