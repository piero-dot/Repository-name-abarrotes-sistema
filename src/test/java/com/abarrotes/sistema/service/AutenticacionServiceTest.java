package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @Test
    void autenticaPasswordBcrypt() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        Usuario usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPasswordHash(encoder.encode("Admin123*"));
        usuario.setActivo(1);
        when(usuarioRepository.findByUsernameIgnoreCaseAndActivo("admin", 1)).thenReturn(Optional.of(usuario));
        AutenticacionService service = new AutenticacionService(usuarioRepository, encoder);

        assertTrue(service.autenticar("admin", "Admin123*").isPresent());
    }
}
