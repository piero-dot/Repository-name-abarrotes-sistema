package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AutenticacionService {
    private static final Logger log = LoggerFactory.getLogger(AutenticacionService.class);
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AutenticacionService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Usuario> autenticar(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return Optional.empty();
        }
        Optional<Usuario> encontrado = usuarioRepository.findByUsernameIgnoreCaseAndActivo(username.trim(), 1);
        if (encontrado.isEmpty()) {
            log.warn("Intento de acceso con usuario inexistente: {}", username);
            return Optional.empty();
        }
        Usuario usuario = encontrado.get();
        String almacenada = usuario.getPasswordHash();
        boolean valida = almacenada != null && almacenada.startsWith("$2")
                ? passwordEncoder.matches(password, almacenada)
                : password.equals(almacenada);
        if (!valida) {
            log.warn("Contraseña incorrecta para el usuario: {}", username);
            return Optional.empty();
        }
        if (almacenada == null || !almacenada.startsWith("$2")) {
            usuario.setPasswordHash(passwordEncoder.encode(password));
            usuarioRepository.save(usuario);
        }
        log.info("Inicio de sesión correcto: {}", usuario.getUsername());
        return Optional.of(usuario);
    }
}
