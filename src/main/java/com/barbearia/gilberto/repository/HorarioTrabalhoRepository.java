package com.barbearia.gilberto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barbearia.gilberto.model.HorarioTrabalho;

public interface HorarioTrabalhoRepository extends JpaRepository<HorarioTrabalho , Integer>{

    List<HorarioTrabalho> findByProfissionalId(Integer profissionalId);

    List<HorarioTrabalho> findByProfissionalIdAndDiaSemana(Integer profissionalId, Integer diaSemana);
}
