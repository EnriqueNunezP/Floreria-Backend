package com.floreria.backend_floreria.controller;

import com.floreria.backend_floreria.config.JwtUtil;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private static final List<String> ROLES_VALIDOS = List.of("ADMIN", "VENDEDOR", "CLIENTE");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody Usuario request) {
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email y contraseña obligatorios"));
        }

        if (usuarioRepository.findByEmail(request.getEmail().trim()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "El correo ya está registrado"));
        }

        String rolSolicitado = request.getRol() != null ? request.getRol().trim().toUpperCase() : "CLIENTE";
        String rolFinal = ROLES_VALIDOS.contains(rolSolicitado) ? rolSolicitado : "CLIENTE";

        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.getNombre() != null && !request.getNombre().isBlank()
                ? request.getNombre().trim()
                : "Usuario Florería");
        nuevo.setEmail(request.getEmail().trim());
        nuevo.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevo.setRol(rolFinal);

        Usuario guardado = usuarioRepository.save(nuevo);
        String token = jwtUtil.generarToken(guardado.getEmail(), guardado.getRol());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", token,
                "email", guardado.getEmail(),
                "nombre", guardado.getNombre(),
                "rol", guardado.getRol()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String email = credenciales.get("email");
        String password = credenciales.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Debes enviar email y password"));
        }

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email.trim());
        if (usuarioOpt.isEmpty() || !passwordEncoder.matches(password, usuarioOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Credenciales inválidas"));
        }

        Usuario usuario = usuarioOpt.get();
        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "email", usuario.getEmail(),
                "nombre", usuario.getNombre(),
                "rol", usuario.getRol()
        ));
    }
}