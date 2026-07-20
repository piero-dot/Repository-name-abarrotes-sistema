package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsernameIgnoreCaseAndActivo(String username, Integer activo);
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    List<Usuario> findAllByOrderByNombreAscApellidoAsc();
}
