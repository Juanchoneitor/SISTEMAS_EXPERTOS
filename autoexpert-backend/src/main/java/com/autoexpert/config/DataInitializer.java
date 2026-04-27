package com.autoexpert.config;

import com.autoexpert.model.Rol;
import com.autoexpert.model.Usuario;
import com.autoexpert.repository.RolRepository;
import com.autoexpert.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea los usuarios por defecto (admin y tecnico demo) con contrasena
 * codificada en BCrypt usando el PasswordEncoder real de la aplicacion.
 *
 * Credenciales:
 *   admin@autoexpert.com   / admin123
 *   tecnico@autoexpert.com / tecnico123
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        crearSiNoExiste("Administrador", "admin@autoexpert.com", "admin123", "ADMIN");
        crearSiNoExiste("Tecnico Demo", "tecnico@autoexpert.com", "tecnico123", "TECNICO");
    }

    private void crearSiNoExiste(String nombre, String email, String password, String nombreRol) {
        if (usuarioRepository.existsByEmail(email)) return;
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("Rol " + nombreRol + " no existe"));
        Usuario u = Usuario.builder()
                .nombre(nombre)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .rol(rol)
                .activo(true)
                .build();
        usuarioRepository.save(u);
        log.info("Usuario por defecto creado: {}", email);
    }
}
