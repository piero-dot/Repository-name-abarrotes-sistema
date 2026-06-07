package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsernameAndPasswordHashAndActivo(String username, String passwordHash, Integer activo);
}