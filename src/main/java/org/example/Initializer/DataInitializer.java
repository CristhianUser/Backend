package org.example.Initializer;

import lombok.RequiredArgsConstructor;
import org.example.entity.Rol;
import org.example.entity.Roles;
import org.example.repository.RolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RolRepository rolRepository;

    @Override
    public void run(String... args) throws Exception {
        // 1. Inicializar USER
        if(rolRepository.findByNombreRol(Roles.USER.name()).isEmpty()){
            Rol rolUser = new Rol();
            rolUser.setNombreRol(Roles.USER.name());
            rolRepository.save(rolUser);
        }

        // 2. Inicializar ADMIN
        if(rolRepository.findByNombreRol(Roles.ADMIN.name()).isEmpty()){
            Rol rolAdmin = new Rol();
            rolAdmin.setNombreRol(Roles.ADMIN.name());
            rolRepository.save(rolAdmin);
        }
    }
}
