package com.barbearia.gilberto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import com.barbearia.gilberto.model.Servico;
import com.barbearia.gilberto.repository.ServicoRepository;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    @Autowired
    private ServicoRepository servicoRepository;


    @GetMapping
    public List<Servico> lista(){

        return servicoRepository.findByAtivoTrue();
    }

}
