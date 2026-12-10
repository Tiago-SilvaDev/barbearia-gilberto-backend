package com.barbearia.gilberto.repository;
import java.time.LocalDateTime;
import com.barbearia.gilberto.model.Perfil;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barbearia.gilberto.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario , Integer>{

    List<Usuario> findByNome(String nome);

    long countByPerfil(Perfil perfil);

    long countByPerfilAndCriadoEmBetween(
        Perfil perfil,
        LocalDateTime inicio,
        LocalDateTime fim
    );

    Optional<Usuario> findByEmail(String email);


}
