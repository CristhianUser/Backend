package org.example.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.constants.Constans;
import org.example.entity.PersonaEntity;
import org.example.entity.Rol;
import org.example.entity.Roles;
import org.example.ofeign.ReniecClient;
import org.example.repository.PersonaRepository;
import org.example.repository.RolRepository;
import org.example.request.PersonaRequest;
import org.example.request.PersonaUpdate;
import org.example.request.SignInRequest;
import org.example.response.PersonaResponse;
import org.example.response.ReniecResponse;
import org.example.response.SignInResponse;
import org.example.retrofit.ReniecRetrofitImpl;
import org.example.retrofit.ReniecService;
import org.example.service.JwtService;
import org.example.service.PersonaService;
import org.example.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import retrofit2.Call;
import retrofit2.Response;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonaServiceImpl implements PersonaService {
    
    private final ReniecClient reniecClient;
    private final PasswordEncoder passwordEncoder;
    // retrofit
    private final ReniecService reniecService = ReniecRetrofitImpl.getClient().create(ReniecService.class);
    @Value("${token.api}")
    private String token;

    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    @Override
    public PersonaResponse crearPersona(PersonaRequest request) throws Exception {
        PersonaEntity personaEntity = getEntity(request);
        if (personaRepository.findByNumDoc(personaEntity.getNumDoc()).isPresent()){
            throw new RuntimeException("Ya exise un usuario registrado con ese numero de documento");
        }
        personaEntity.setRoles(Collections.singleton(getRoles(Roles.USER)));
        personaRepository.save(personaEntity);
        PersonaResponse p1 = getResponse(personaEntity);
        return p1;
    }

    @Override
    public PersonaResponse crearAdmin(PersonaRequest request) {
        PersonaEntity personaEntity = getEntity(request);
        if (personaRepository.findByNumDoc(personaEntity.getNumDoc()).isPresent()){
            throw new RuntimeException("El dni ya esta asignado a un usuario");
        }
        Set<Rol> roles = new HashSet<>();
        roles.add(getRoles(Roles.USER));
        roles.add(getRoles(Roles.ADMIN));

        personaEntity.setRoles(roles);
        personaRepository.save(personaEntity);
        return getResponse(personaEntity);
    }

    @Override
    public SignInResponse signIn(SignInRequest signInRequest) {
        var usuario = personaRepository.findByNumDoc(signInRequest.getDocumento()).
                orElseThrow(() -> new UsernameNotFoundException("ERROR NO SE ENCONTRO AL USUARIO"));

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(signInRequest.getDocumento(),signInRequest.getContraseña()));

        var token = jwtService.generarToken(usuario, usuario);
        var refresh = jwtService.generateRefreshToken(new HashMap<>(), usuario);
        return SignInResponse.builder()
                .accessToken(token)
                .refreshToken(refresh)
                .build();
    }

    @Override
    public SignInResponse getTokenRefreshToken(String refreshToken) throws IllegalAccessException {
        if(!jwtService.isRefreshToken(refreshToken)){
            throw new RuntimeException("ERROR EL TOKEN INGRESADO NO ES UN REFRESH");
        }
        String userDoc = jwtService.extractUsername(refreshToken);

        PersonaEntity persona = personaRepository.findByNumDoc(userDoc).
                orElseThrow(() -> new UsernameNotFoundException("ERROR EL USUARIO DEL TOKEN NO SE ENCONTRO EN LA BD"));

        UserDetails userDetails = usuarioService.userDetailsService().loadUserByUsername(persona.getNumDoc());
        if(!jwtService.validateToken(refreshToken, persona)){
            throw new IllegalAccessException("ERROR EL REFRESHTOKEN NO LE PERTENECE AL USUARIO O ESTA VENCIDO");
        }

        String newAccess = jwtService.generarToken(userDetails, persona);
        var newRefresh = jwtService.generateRefreshToken(new HashMap<>(), userDetails);

        return SignInResponse.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .build();
    }

    @Override
    public PersonaResponse SignIn(SignInRequest signInRequest) {
        Optional<PersonaEntity> personaOptional = personaRepository.findByNumDoc(signInRequest.getDocumento());
        if (personaOptional.isEmpty()){
            throw new RuntimeException("El DNI ingresado no está registrado.");
        }
        PersonaEntity persona = personaOptional.get();
        if (!passwordEncoder.matches(signInRequest.getContraseña(), persona.getContraseña())){
            throw new RuntimeException("Contraseña incorrecta.");
        }
        return getResponse(persona);
    }

    @Override
    public List<ReniecResponse> listarPersonas() {
        List<PersonaEntity> personaEntities = personaRepository.findAll();
        List<ReniecResponse> personas = new ArrayList<>();
        for (PersonaEntity personaEntity:personaEntities){
            String personaDoc = personaEntity.getNumDoc();
            ReniecResponse response = reniecClient.getPersonaReniec(personaDoc,"Bearer " + token);
            personas.add(response);
        }
        return personas;
    }

    @Override
    public PersonaResponse buscarPersona(String dni) {
        PersonaEntity personaEntity = personaRepository.findByNumDoc(dni).orElseThrow(() -> new EntityNotFoundException("Usuario con el dni :" +dni+ " no se encontro dentro de la base de datos"));
        PersonaResponse personaResponse = getResponse(personaEntity);
        return personaResponse;
    }

    @Override
    public PersonaResponse actualizarDatos(String dni, PersonaUpdate personaUpdate) {
        PersonaEntity personaEntity = personaRepository.findByNumDoc(dni).orElseThrow(()->new RuntimeException("No existe un usuario con ese ese documento: "+dni));
        personaEntity.setNombres(personaUpdate.getNombres());
        personaEntity.setApellidos(personaUpdate.getApellidoPaterno() + " " +personaUpdate.getApellidoMaterno());
        personaRepository.save(personaEntity);
        return getResponse(personaEntity);
    }

    @Override
    public PersonaResponse actualizarPersona(String dni, PersonaRequest personaRequest) {
        Optional<PersonaEntity> personaOptional = personaRepository.findByNumDoc(dni);

        if (personaOptional.isPresent()){
            PersonaEntity personaExistente = personaOptional.get();
            PersonaEntity nuevaPersona = getEntity(personaRequest);
            personaExistente.setNombres(nuevaPersona.getNombres());
            personaExistente.setNumDoc(nuevaPersona.getNumDoc());
            personaExistente.setApellidos(nuevaPersona.getApellidos());
            personaExistente.setDate_crea(new Timestamp(System.currentTimeMillis()));
            personaRepository.save(personaExistente);
            return getResponse(nuevaPersona);
        }
        return null;
    }

    @Override
    public List<PersonaResponse> listaPersonasbyBD() {
        List<PersonaResponse> personaResponses = new ArrayList<>();
        List<PersonaEntity> personaEntities = personaRepository.findAll();
        for(PersonaEntity personaEntity:personaEntities){
            PersonaResponse personaResponse = getResponse(personaEntity);
            Set<String> nombresroles = personaEntity.getRoles()
                    .stream().map(rol -> rol.getNombreRol()).collect(Collectors.toSet());
            personaResponse.setRoles(nombresroles);
            personaResponses.add(personaResponse);
        }
        return personaResponses;
    }

    private PersonaEntity getEntity(PersonaRequest personaRequest) {
        ReniecResponse response = reniecClient.getPersonaReniec(personaRequest.getDni(), "Bearer " + token);
        PersonaEntity personaEntity = new PersonaEntity();
        if (response != null) {
            personaEntity.setNombres(response.getFirst_name());
            personaEntity.setApellidos(response.getFirst_last_name() + " " + response.getSecond_last_name());
            personaEntity.setNumDoc(response.getDocument_number());
            personaEntity.setContraseña(passwordEncoder.encode(personaRequest.getPassword()));
            personaEntity.setTipoDoc("1");
            personaEntity.setUsua_crea(response.getFull_name());
            personaEntity.setDate_crea(new Timestamp(System.currentTimeMillis()));
            personaEntity.setIsAccountNonLocked(Constans.STATUS_ACTIVE);
            personaEntity.setIsAccountNonExpired(Constans.STATUS_ACTIVE);
            personaEntity.setIsEnabled(Constans.STATUS_ACTIVE);
            personaEntity.setIsCredentialsNonExpired(Constans.STATUS_ACTIVE);
            return personaEntity;
        }
        return null;
    }
    
    private PersonaEntity getEntityRetrofit(PersonaRequest personaRequest) throws Exception{
        Call<ReniecResponse> callReniec = reniecService.getPersonaReniec(
                "Bearer " + token,
                personaRequest.getDni());

        Response<ReniecResponse> execute = callReniec.execute();
        
        if (execute.isSuccessful() && Objects.nonNull(execute.body())) {
            ReniecResponse response = execute.body();
            PersonaEntity personaEntity = new PersonaEntity();
            personaEntity.setNombres(response.getFull_name());

            return personaEntity;
        }
        return null;
    }

    private PersonaResponse getResponse(PersonaEntity personaEntity){
        PersonaResponse personaResponse = new PersonaResponse();
        personaResponse.setId(personaEntity.getId());
        personaResponse.setNombres(personaEntity.getNombres());
        personaResponse.setApellidoPaterno(personaEntity.getApellidos().split(" ")[0]);
        personaResponse.setApellidoMaterno(personaEntity.getApellidos().split(" ")[1]);
        personaResponse.setNumeroDoc(personaEntity.getNumDoc());
        return personaResponse;
    }

    private Rol getRoles(Roles rolBuscado){
        return rolRepository.findByNombreRol(rolBuscado.name())
                .orElseThrow(()-> new RuntimeException("Rol no existe"));
    }

}
