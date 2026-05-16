package org.example.controller;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.example.request.PersonaRequest;
import org.example.request.RefreshRequest;
import org.example.request.SignInRequest;
import org.example.response.PersonaResponse;
import org.example.response.SignInResponse;
import org.example.service.PersonaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Key;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/api/auth/v1")
@RequiredArgsConstructor
public class AuthController {
    private final PersonaService personaService;

    @PostMapping("/signUp/user")
    public PersonaResponse registrarPersona(@RequestBody PersonaRequest personaRequest) throws Exception {
       return personaService.crearPersona(personaRequest);
    }

    @PostMapping("/signUp/admin")
    public PersonaResponse registrarAdmin(@RequestBody PersonaRequest personaRequest){
        return personaService.crearAdmin(personaRequest);
    }

    @PostMapping("/SignIn")
    public ResponseEntity<SignInResponse> loginPersona(@RequestBody SignInRequest signInRequest){
        return ResponseEntity.ok(personaService.signIn(signInRequest));
    }

    @PostMapping("/refreshToken")
    public ResponseEntity<SignInResponse> refreshToken(@RequestBody RefreshRequest refreshRequest) throws IllegalAccessException {
        return ResponseEntity.ok(personaService.getTokenRefreshToken(refreshRequest.getRefreshToken()));
    }

    @GetMapping("/lista/personas")
    public List<PersonaResponse> personaResponseList(){
        return personaService.listaPersonasbyBD();
    }

    @GetMapping("/clave")
    public ResponseEntity<String> getClave(){
        Key key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        String dato = Base64.getEncoder().encodeToString(key.getEncoded());
        return ResponseEntity.ok(dato);
    }

}
