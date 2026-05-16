package org.example.service;

import org.example.entity.PersonaEntity;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

public interface JwtService {
    String extractUsername(String token);
    String generarToken(UserDetails userDetails, PersonaEntity personaEntity);
    boolean validateToken(String token, UserDetails userDetails);
    String generateRefreshToken(Map<String,Object> extraClaims, UserDetails userDetails);
    boolean isRefreshToken(String token);
}
