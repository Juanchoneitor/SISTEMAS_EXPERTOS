package com.autoexpert.service;

import com.autoexpert.dto.AuthDtos.*;
import com.autoexpert.exception.BadRequestException;
import com.autoexpert.exception.NotFoundException;
import com.autoexpert.model.Rol;
import com.autoexpert.model.Usuario;
import com.autoexpert.repository.RolRepository;
import com.autoexpert.repository.UsuarioRepository;
import com.autoexpert.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new BadRequestException("El email ya esta registrado");
        }
        Rol rol = rolRepository.findByNombre(req.rol().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Rol invalido: " + req.rol()));

        Usuario u = Usuario.builder()
                .nombre(req.nombre())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .rol(rol)
                .activo(true)
                .build();
        usuarioRepository.save(u);

        String token = jwtService.generateToken(toUserDetails(u));
        return new AuthResponse(token, u.getId(), u.getNombre(), u.getEmail(), rol.getNombre());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );
        Usuario u = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        String token = jwtService.generateToken(toUserDetails(u));
        return new AuthResponse(token, u.getId(), u.getNombre(), u.getEmail(), u.getRol().getNombre());
    }

    private org.springframework.security.core.userdetails.UserDetails toUserDetails(Usuario u) {
        return new User(
                u.getEmail(),
                u.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().getNombre()))
        );
    }
}
