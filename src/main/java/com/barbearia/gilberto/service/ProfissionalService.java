package com.barbearia.gilberto.service;

import com.barbearia.gilberto.repository.ProfissionalRepository;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.barbearia.gilberto.model.Profissional;

@Service
public class ProfissionalService {


    @Autowired
    private ProfissionalRepository profissionalRepository;



    public List<Profissional> findAll(){
        return profissionalRepository.findAll();
    }

    public List<Profissional> findByAtivo(Boolean ativo){
        return profissionalRepository.findByAtivo(ativo);
    }

    public List<Profissional> buscarPorServico(Integer id){

        return profissionalRepository.findByServico(id);
    }

}
