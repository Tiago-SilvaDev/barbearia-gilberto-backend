package com.barbearia.gilberto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.barbearia.gilberto.model.Profissional;

public interface ProfissionalRepository extends JpaRepository<Profissional , Integer> {

    List<Profissional> findByAtivo(Boolean ativo);

    @Query(value = """
            SELECT p.* from profissional p
            JOIN profissional_servico ps ON p.id = ps.profissional_id
            where ps.servico_id = :servicoId and p.ativo = 1
        """, nativeQuery = true)
    List<Profissional> findByServico(@Param ("servicoId") Integer servicoId);

    List<Profissional> findAll();
}
