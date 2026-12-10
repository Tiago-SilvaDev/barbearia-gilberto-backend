package com.barbearia.gilberto.controller;

import java.util.List;

import com.barbearia.gilberto.dto.CadastroUsuarioDTO;
import com.barbearia.gilberto.dto.LoginUsuarioDTO;
import com.barbearia.gilberto.dto.LoginRespostaDTO;
import com.barbearia.gilberto.model.Usuario;
import com.barbearia.gilberto.repository.UsuarioRepository;
import com.barbearia.gilberto.service.JwtService;
import com.barbearia.gilberto.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
@Autowired
private JwtService jwtService;

@Autowired
private UsuarioRepository usuarioRepository;

@Autowired
private UsuarioService usuarioService;

// Listar todos os usuários
@GetMapping
public List<Usuario> listar() {
    return usuarioRepository.findAll();
}

// Buscar usuário por ID
@GetMapping("/{id}")
public Usuario buscarPorId(
        @PathVariable Integer id,
        Authentication autenticacao) {

    return usuarioService.buscarPorID(id, autenticacao.getName())
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
}

// Deletar usuário - somente ADMIN
@DeleteMapping("/{id}")
public void deletarPorId(
        @PathVariable Integer id,
        Authentication autenticacao) {

    usuarioService.deletarPorID(id, autenticacao.getName());
}

// Atualizar usuário
@PutMapping("/{id}")
public Usuario atualizarPorID(
        @PathVariable Integer id,
        @RequestBody Usuario dados,
        Authentication autenticacao) {

    return usuarioService.atualizarPorId(
            id,
            dados,
            autenticacao.getName()
    );
}

// Total de clientes - ADMIN
@GetMapping("/total-clientes")
public long contarClientes() {
    return usuarioService.contarClientes();
}

// Novos clientes no mês - ADMIN
@GetMapping("/novos-clientes-mes")
public long contarNovosClientesNoMes() {
    return usuarioService.contarNovosClientesNoMes();
}

// Cadastrar usuário
@PostMapping
public Usuario cadastrarUsuario(@RequestBody CadastroUsuarioDTO dados) {
    return usuarioService.cadastrarUsuario(dados);
}

// Login
@PostMapping("/login")
public LoginRespostaDTO login(@RequestBody LoginUsuarioDTO dados) {

    Usuario usuario = usuarioService.autenticar(
            dados.getEmail(),
            dados.getSenha()
    );

    String token = jwtService.gerarToken(usuario.getEmail());

    System.out.println("JWT gerado com sucesso!");

    LoginRespostaDTO resposta = new LoginRespostaDTO();

    resposta.setToken(token);
    resposta.setId(usuario.getId());
    resposta.setNome(usuario.getNome());
    resposta.setEmail(usuario.getEmail());
    resposta.setPerfil(usuario.getPerfil());

    System.out.println("Resposta do login montada com sucesso!");

    return resposta;
}
}