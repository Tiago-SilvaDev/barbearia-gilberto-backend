package com.barbearia.gilberto.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barbearia.gilberto.model.Agendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {

    boolean existsByProfissionalIdAndStatusNotAndDataHoraInicioBeforeAndDataHoraFimAfter(
        Integer profissionalId,
        String status,
        LocalDateTime dataHoraFim,
        LocalDateTime dataHoraInicio
    );

    boolean existsByProfissionalIdAndIdNotAndStatusNotAndDataHoraInicioBeforeAndDataHoraFimAfter(
        Integer profissionalId,
        Integer agendamentoId,
        String status,
        LocalDateTime dataHoraFim,
        LocalDateTime dataHoraInicio
    );

    List<Agendamento> findByProfissionalIdAndDataHoraInicioBetween(
        Integer profissionalId,
        LocalDateTime inicio,
        LocalDateTime fim
    );

    List<Agendamento> findByUsuarioId(Integer usuarioId);

    List<Agendamento> findByDataHoraInicioBetween(
        LocalDateTime inicio,
        LocalDateTime fim
    );

    List<Agendamento> findByDataHoraInicioBetweenAndStatus(
        LocalDateTime inicio,
        LocalDateTime fim,
        String status
    );

    long countByDataHoraInicioBetweenAndStatus(
        LocalDateTime inicio,
        LocalDateTime fim,
        String status
    );

    long countByDataHoraInicioBetween(
        LocalDateTime inicio,
        LocalDateTime fim
    );

}
