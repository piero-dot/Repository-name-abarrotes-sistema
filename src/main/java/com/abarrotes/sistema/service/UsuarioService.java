package com.abarrotes.sistema.service;

import com.abarrotes.sistema.dto.UsuarioForm;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAscApellidoAsc();
    }

    public UsuarioForm obtenerFormulario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        UsuarioForm form = new UsuarioForm();
        form.setIdUsuario(usuario.getIdUsuario());
        form.setNombre(usuario.getNombre());
        form.setApellido(usuario.getApellido());
        form.setUsername(usuario.getUsername());
        form.setRol(usuario.getRol());
        return form;
    }

    @Transactional
    public Usuario guardar(UsuarioForm form) {
        Usuario usuario = form.getIdUsuario() == null
                ? new Usuario()
                : usuarioRepository.findById(form.getIdUsuario()).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuarioRepository.findByUsernameIgnoreCase(form.getUsername().trim()).ifPresent(existente -> {
            if (usuario.getIdUsuario() == null || !existente.getIdUsuario().equals(usuario.getIdUsuario())) {
                throw new IllegalArgumentException("El nombre de usuario ya está registrado");
            }
        });
        String password = form.getPassword() == null ? "" : form.getPassword().trim();
        if (usuario.getIdUsuario() == null && password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        if (!password.isBlank() && password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        usuario.setNombre(form.getNombre().trim());
        usuario.setApellido(form.getApellido().trim());
        usuario.setUsername(form.getUsername().trim());
        usuario.setRol(form.getRol());
        usuario.setActivo(1);
        if (!password.isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(password));
        }
        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Usuario guardado: id={}, username={}, rol={}", guardado.getIdUsuario(), guardado.getUsername(), guardado.getRol());
        return guardado;
    }

    @Transactional
    public void desactivar(Integer id, Integer usuarioActualId) {
        if (id.equals(usuarioActualId)) {
            throw new IllegalArgumentException("No puede desactivar su propia cuenta");
        }
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setActivo(0);
        usuarioRepository.save(usuario);
        log.info("Usuario desactivado: id={}, username={}", usuario.getIdUsuario(), usuario.getUsername());
    }

    @Transactional
    public void activar(Integer id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setActivo(1);
        usuarioRepository.save(usuario);
        log.info("Usuario activado: id={}, username={}", usuario.getIdUsuario(), usuario.getUsername());
    }
}
