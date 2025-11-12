package com.tpo.cafe.service;

import com.tpo.cafe.config.JwtService;
import com.tpo.cafe.dto.AuthRequest;
import com.tpo.cafe.dto.AuthResponse;
import com.tpo.cafe.dto.RegisterRequest;
import com.tpo.cafe.entity.Usuario;
import com.tpo.cafe.repo.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest req) {
        if (usuarioRepo.existsByUsuario(req.usuario())) throw new RuntimeException("usuario ya existe");
        if (usuarioRepo.existsByEmail(req.email())) throw new RuntimeException("email ya existe");
        Usuario.Rol rol = Usuario.Rol.valueOf(req.rol().toUpperCase());
        Usuario u = Usuario.builder()
                .usuario(req.usuario())
                .email(req.email())
                .contrasenia(passwordEncoder.encode(req.contrasenia()))
                .nombre(req.nombre())
                .apellido(req.apellido())
                .rol(rol)
                .build();
        usuarioRepo.save(u);
        String token = jwtService.generateToken(u);
        return new AuthResponse(token);
    }

    public AuthResponse authenticate(AuthRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.usuario(), req.contrasenia()));
        String token = jwtService.generateToken(usuarioRepo.findByUsuario(req.usuario()).orElseThrow());
        return new AuthResponse(token);
    }
}
