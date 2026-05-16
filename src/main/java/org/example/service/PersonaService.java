package org.example.service;


import org.example.entity.PersonaEntity;
import org.example.request.PersonaRequest;
import org.example.request.PersonaUpdate;
import org.example.request.SignInRequest;
import org.example.response.PersonaResponse;
import org.example.response.ReniecResponse;
import org.example.response.SignInResponse;

import java.util.List;

public interface PersonaService {
    PersonaResponse crearPersona(PersonaRequest request) throws Exception;
    PersonaResponse crearAdmin(PersonaRequest request);
    SignInResponse signIn(SignInRequest signInRequest);
    SignInResponse getTokenRefreshToken(String refreshToken) throws IllegalAccessException;
    PersonaResponse SignIn(SignInRequest signInRequest);
    List<ReniecResponse> listarPersonas();
    PersonaResponse buscarPersona(String dni);
    PersonaResponse actualizarDatos(String dni, PersonaUpdate personaUpdate);
    PersonaResponse actualizarPersona(String dni, PersonaRequest personaRequest);
    List<PersonaResponse> listaPersonasbyBD();
}
