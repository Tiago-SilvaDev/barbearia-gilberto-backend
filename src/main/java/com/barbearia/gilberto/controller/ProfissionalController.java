package com.barbearia.gilberto.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.barbearia.gilberto.model.Profissional;
import com.barbearia.gilberto.repository.ProfissionalRepository;
import com.barbearia.gilberto.service.ProfissionalService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {

    @Autowired
    private  ProfissionalRepository profissionalRepository;

    @Autowired
    private ProfissionalService profissionalService;

    @GetMapping
    public List<Profissional> listarTodos(){
        return profissionalService.findAll();
    }

    @GetMapping ("/inativos")
    public List<Profissional> listarAtivos(){

        return profissionalService.findByAtivo(true);

    }

    @GetMapping(params = "servicoId")
    public List<Profissional> listarPorServico(@RequestParam Integer servicoId){

        return profissionalService.buscarPorServico(servicoId);
    }
}
