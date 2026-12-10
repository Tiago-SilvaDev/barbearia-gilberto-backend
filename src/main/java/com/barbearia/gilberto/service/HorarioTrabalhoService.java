package com.barbearia.gilberto.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.barbearia.gilberto.model.HorarioTrabalho;
import com.barbearia.gilberto.repository.HorarioTrabalhoRepository;

@Service
public class HorarioTrabalhoService {

    @Autowired
    HorarioTrabalhoRepository horarioTrabalhoRepository;

    public  List<HorarioTrabalho> buscarPorProfissional(Integer profissionalId){

        return  horarioTrabalhoRepository.findByProfissionalId(profissionalId);
    }

    public List<HorarioTrabalho> buscarPorProfissionalEDia(
        Integer profissionalId, Integer diaSemana)  {
            return horarioTrabalhoRepository.findByProfissionalIdAndDiaSemana(profissionalId, diaSemana);
        }
}
