package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.PersonaEntity;
import org.example.request.PersonaRequest;
import org.example.request.PersonaUpdate;
import org.example.response.PersonaResponse;
import org.example.response.ReniecResponse;
import org.example.service.PersonaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1")
@RequiredArgsConstructor
public class PersonaController {
    private final PersonaService personaService;
    @PostMapping("/createPersona")
    public PersonaResponse crearPersona(@RequestBody PersonaRequest personaRequest) throws Exception {
        return personaService.crearPersona(personaRequest);
    }

    @PostMapping("/actualizar/{dni}")
    public PersonaResponse actualizarPersona(@PathVariable String dni, @RequestBody PersonaRequest personaRequest){
        return personaService.actualizarPersona(dni, personaRequest);
    }

    @PostMapping("/actualizarDatos/{dni}")
    public PersonaResponse actualizarDatosPersona(@PathVariable String dni, @RequestBody PersonaUpdate personaUpdate){
        return personaService.actualizarDatos(dni,personaUpdate);
    }

    @GetMapping("/listaByReniec")
    public List<ReniecResponse> listaPersonas(){
        return personaService.listarPersonas();
    }

    @GetMapping("/listUsuarios")
    public List<PersonaResponse> listaPersonasByDb(){
        return personaService.listaPersonasbyBD();
    }

    @GetMapping("/find/{dni}")
    public PersonaResponse buscarPersona(@PathVariable String dni){
        return personaService.buscarPersona(dni);
    }

}
