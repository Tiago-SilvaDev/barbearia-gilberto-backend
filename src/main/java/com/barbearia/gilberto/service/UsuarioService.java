package com.barbearia.gilberto.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import com.barbearia.gilberto.dto.CadastroUsuarioDTO;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.barbearia.gilberto.model.Perfil;
import com.barbearia.gilberto.model.Usuario;
import com.barbearia.gilberto.repository.UsuarioRepository;

@Service
public class UsuarioService {

@Autowired
private PasswordEncoder passwordEncoder;

@Autowired
private UsuarioRepository usuarioRepository;

// Busca o usuário autenticado pelo e-mail extraído do JWT
private Usuario buscarUsuarioAutenticado(String email) {

    return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
}

// Verifica se o usuário é ADMIN ou dono do cadastro
private Usuario verificarPermissao(Integer id, String email) {

    Usuario usuarioAutenticado = buscarUsuarioAutenticado(email);

    if (usuarioAutenticado.getPerfil() != Perfil.ADMIN
            && !Objects.equals(usuarioAutenticado.getId(), id)) {

        throw new AccessDeniedException(
                "Você não tem permissão para acessar este usuário!"
        );
    }

    return usuarioAutenticado;
}

// Buscar usuário por ID
public Optional<Usuario> buscarPorID(Integer id, String email) {

    verificarPermissao(id, email);

    return usuarioRepository.findById(id);
}

// Deletar usuário - somente ADMIN
public void deletarPorID(Integer id, String email) {

    Usuario usuarioAutenticado = buscarUsuarioAutenticado(email);

    if (usuarioAutenticado.getPerfil() != Perfil.ADMIN) {
        throw new AccessDeniedException(
                "Somente administradores podem excluir usuários!"
        );
    }

    usuarioRepository.deleteById(id);
}

// Atualizar usuário - próprio cadastro ou ADMIN
public Usuario atualizarPorId(Integer id, Usuario dados, String email) {

    verificarPermissao(id, email);

    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    usuario.setNome(dados.getNome());
    usuario.setEmail(dados.getEmail());
    usuario.setTelefone(dados.getTelefone());

    return usuarioRepository.save(usuario);
}

// Contar clientes
public long contarClientes() {

    return usuarioRepository.countByPerfil(Perfil.CLIENTE);
}

// Contar novos clientes no mês
public long contarNovosClientesNoMes() {

    LocalDate hoje = LocalDate.now();

    LocalDateTime inicio = hoje.withDayOfMonth(1).atStartOfDay();

    LocalDateTime fim = hoje.plusMonths(1)
            .withDayOfMonth(1)
            .atStartOfDay()
            .minusNanos(1);

    return usuarioRepository.countByPerfilAndCriadoEmBetween(
            Perfil.CLIENTE,
            inicio,
            fim
    );
}

// Cadastrar usuário
public Usuario cadastrarUsuario(CadastroUsuarioDTO dados) {

    Usuario usuario = new Usuario();

    usuario.setNome(dados.getNomeCompleto());
    usuario.setEmail(dados.getEmail());
    usuario.setTelefone(dados.getTelefone());

    usuario.setSenhaHash(passwordEncoder.encode(dados.getSenhaHash()));

    usuario.setPerfil(Perfil.CLIENTE);

    return usuarioRepository.save(usuario);
}

// Autenticar usuário
public Usuario autenticar(String email, String senha) {

    Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("E-mail não encontrado"));

    System.out.println("E-mail encontrado: " + usuario.getEmail());
    System.out.println("Hash encontrado: " + (usuario.getSenhaHash() != null));
    System.out.println("Senha corresponde: "
            + passwordEncoder.matches(senha, usuario.getSenhaHash()));

    if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
        throw new RuntimeException("E-mail ou senha incorretos");
    }

    return usuario;
}

}