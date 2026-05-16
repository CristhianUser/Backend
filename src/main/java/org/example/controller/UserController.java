package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/user/v1")
@RestController
@RequiredArgsConstructor
public class UserController {
    @GetMapping("/saludo")
    public ResponseEntity<String> saludo(){
        return ResponseEntity.ok("Hola usuario");
    }
}
