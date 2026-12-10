package com.barbearia.gilberto.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import com.barbearia.gilberto.repository.CadastroRepository;

import com.barbearia.gilberto.model.Cadastro;
@RestController
@RequestMapping("/clientes")
@CrossOrigin(origins = "http://localhost:4200","https://sistema-barbearia-gilberto.vercel.app")
public class CadastroController {

    @Autowired
    private CadastroRepository cadastroRepository;

    @PostMapping
    public void criarUsuario(@RequestBody Cadastro cadastro){
        cadastroRepository.save(cadastro);
    }

}
