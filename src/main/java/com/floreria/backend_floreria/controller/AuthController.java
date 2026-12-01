package com.floreria.backend_floreria.controller;

import com.floreria.backend_floreria.config.JwtUtil;
import com.floreria.backend_floreria.config.OpenApiConfig;
import com.floreria.backend_floreria.dto.AuthResponse;
import com.floreria.backend_floreria.dto.LoginRequest;
import com.floreria.backend_floreria.dto.RegistroRequest;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro de clientes y renovación de token JWT")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida email y contraseña (BCrypt) y entrega un token JWT con el rol del usuario.")
    @ApiResponse(responseCode = "200", description = "Login correcto, devuelve el token")
    @ApiResponse(responseCode = "400", description = "Faltan datos")
    @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Usuario usuario = usuarioService.buscarPorEmail(request.email())
                .filter(u -> usuarioService.passwordCorrecta(u, request.password()))
                .orElseThrow(() -> new ReglaNegocioException("Credenciales inválidas", HttpStatus.UNAUTHORIZED));
        return construirRespuesta(usuario);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol CLIENTE y devuelve su token. El rol no se puede elegir.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario nuevo = usuarioService.registrarCliente(request);
        return construirRespuesta(nuevo);
    }

    @PostMapping("/refresh")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Renovar token", description = "Con un token aún válido, entrega uno nuevo con la expiración extendida. Toma el rol actualizado desde la BD.")
    @ApiResponse(responseCode = "200", description = "Token renovado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    public AuthResponse refresh(Authentication authentication) {
        Usuario usuario = usuarioActual(authentication);
        return construirRespuesta(usuario);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Usuario actual", description = "Devuelve los datos del usuario dueño del token (el frontend lo usa para validar la sesión al recargar).")
    @ApiResponse(responseCode = "200", description = "Datos del usuario")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    public Usuario me(Authentication authentication) {
        return usuarioActual(authentication);
    }

    private Usuario usuarioActual(Authentication authentication) {
        return usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new ReglaNegocioException("El usuario del token ya no existe", HttpStatus.UNAUTHORIZED));
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol());
        return new AuthResponse(
                token,
                jwtUtil.extraerExpiracion(token),
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol());
    }
}
