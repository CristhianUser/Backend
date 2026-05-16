package org.example.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.constants.Constans;
import org.example.entity.PersonaEntity;
import org.example.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JwtServiceImpl implements JwtService {
    @Value("${keySignature}")
    private String keySignature;


    @Override
    public String extractUsername(String token) {
        return extractClaim(token,Claims::getSubject);
    }

    @Override
    public String generarToken(UserDetails userDetails, PersonaEntity personaEntity) {
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setClaims(addClaims(userDetails))
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 600000))
                .claim("type",Constans.ACCESS)
                .claim("personaId", personaEntity.getId())
                .claim("nombres", personaEntity.getUsua_crea())
                .claim("documento", personaEntity.getNumDoc())
                .signWith(getSignKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    @Override
    public String generateRefreshToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        String jti = UUID.randomUUID().toString();
        return Jwts.builder()
                .setClaims(addClaims(userDetails))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+800000000))
                .setId(jti)
                .setSubject (userDetails.getUsername())
                .claim("type", Constans.REFRESH)
                .signWith(getSignKey(),SignatureAlgorithm.HS512)
                .compact();
    }

    @Override
    public boolean isRefreshToken(String token) {
        Claims claims = extractAllClaims(token);
        String typeToken = claims.get("type", String.class);
        return Constans.REFRESH.equalsIgnoreCase(typeToken);
    }

    // DESCENCRIPTAR LA LLAVE PARA FIRMAR LOS TOKENS
    private Key getSignKey(){
        byte[] key = Decoders.BASE64.decode(keySignature);
        return Keys.hmacShaKeyFor(key);
    }

    // METODO PARA PARTIR EL TOKEN
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder().setSigningKey(getSignKey()).build()
                .parseClaimsJws(token).getBody();
    }

    //METODO PAR AOBTENER UN ELEMNTO(ATRIBUTO ) DEL PAYLOAD (CLAIM)
    private <T> T extractClaim(String token, Function<Claims,T> claimsTFunction){
        return claimsTFunction.apply(extractAllClaims(token));
    }

    //METODO PARA VALIDAR SI EL TOKEN ESTA EXPIRADO (TRUE == EXPIRO | FALSE == TOKEN VALIDO)
    private boolean isTokenExpired(String token){
        return extractClaim(token,Claims::getExpiration).before(new Date());
    }

    private Map<String, Object> addClaims(UserDetails userDetails){
        Map<String, Object> claims = new HashMap<>();
        claims.put(Constans.CLAVE_AccountNonExpired, userDetails.isAccountNonExpired());
        claims.put(Constans.CLAVE_AccountNonLocked, userDetails.isAccountNonLocked());
        claims.put(Constans.CLAVE_CredentialsNonExpired, userDetails.isCredentialsNonExpired());
        claims.put(Constans.CLAVE_Enabled, userDetails.isEnabled());
        List<String> roles = userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toList());
        claims.put("TypeUser", roles);
        return claims;
    }
}
