package com.floreria.backend_floreria.service;

import com.floreria.backend_floreria.dto.RegistroRequest;
import com.floreria.backend_floreria.dto.UsuarioRequest;
import com.floreria.backend_floreria.exception.RecursoNoEncontradoException;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.repository.BoletaRepository;
import com.floreria.backend_floreria.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    public static final String ROL_CLIENTE = "CLIENTE";

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          BoletaRepository boletaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado (id " + id + ")"));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email.trim().toLowerCase());
    }

    /** Registro público desde la tienda: siempre crea un CLIENTE. */
    @Transactional
    public Usuario registrarCliente(RegistroRequest req) {
        return guardarNuevo(req.nombre(), req.email(), req.password(), ROL_CLIENTE);
    }

    /** Creación por parte del ADMIN: puede asignar cualquier rol. */
    @Transactional
    public Usuario crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria para crear un usuario");
        }
        return guardarNuevo(req.nombre(), req.email(), req.password(), req.rol());
    }

    @Transactional
    public Usuario actualizar(Long id, UsuarioRequest req, String emailAdminActual) {
        Usuario existente = obtener(id);
        String email = req.email().trim().toLowerCase();

        usuarioRepository.findByEmail(email)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("El correo ya está registrado", HttpStatus.CONFLICT);
                });

        if (existente.getEmail().equalsIgnoreCase(emailAdminActual) && !"ADMIN".equals(req.rol())) {
            throw new ReglaNegocioException("No puedes quitarte a ti mismo el rol de ADMIN");
        }

        existente.setNombre(req.nombre().trim());
        existente.setEmail(email);
        existente.setRol(req.rol());
        if (req.password() != null && !req.password().isBlank()) {
            existente.setPassword(passwordEncoder.encode(req.password()));
        }
        return usuarioRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id, String emailAdminActual) {
        Usuario existente = obtener(id);
        if (existente.getEmail().equalsIgnoreCase(emailAdminActual)) {
            throw new ReglaNegocioException("No puedes eliminar tu propio usuario");
        }
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar: el usuario tiene boletas asociadas", HttpStatus.CONFLICT);
        }
        usuarioRepository.delete(existente);
    }

    public boolean passwordCorrecta(Usuario usuario, String passwordPlano) {
        return passwordEncoder.matches(passwordPlano, usuario.getPassword());
    }

    private Usuario guardarNuevo(String nombre, String email, String password, String rol) {
        String emailNormalizado = email.trim().toLowerCase();
        if (usuarioRepository.findByEmail(emailNormalizado).isPresent()) {
            throw new ReglaNegocioException("El correo ya está registrado", HttpStatus.CONFLICT);
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(nombre.trim());
        nuevo.setEmail(emailNormalizado);
        nuevo.setPassword(passwordEncoder.encode(password));
        nuevo.setRol(rol);
        return usuarioRepository.save(nuevo);
    }
}
