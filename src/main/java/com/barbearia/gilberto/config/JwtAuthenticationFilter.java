package com.barbearia.gilberto.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.barbearia.gilberto.model.Usuario;
import com.barbearia.gilberto.repository.UsuarioRepository;
import com.barbearia.gilberto.service.JwtService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

private final JwtService jwtService;
private final UsuarioRepository usuarioRepository;

public JwtAuthenticationFilter(
        JwtService jwtService,
        UsuarioRepository usuarioRepository) {

    this.jwtService = jwtService;
    this.usuarioRepository = usuarioRepository;
}

@Override
protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
) throws ServletException, IOException {

    String autorizacao = request.getHeader("Authorization");

    if (autorizacao != null && autorizacao.startsWith("Bearer ")) {

        String token = autorizacao.substring(7);

        try {

            String email = jwtService.extrairEmail(token);

            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado")
                    );

            var autoridade = new SimpleGrantedAuthority(
                "ROLE_" + usuario.getPerfil().name()
            );

            UsernamePasswordAuthenticationToken autenticacao =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(autoridade)
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(autenticacao);

        } catch (JwtException | IllegalArgumentException erro) {

            SecurityContextHolder.clearContext();
        }
    }

    filterChain.doFilter(request, response);
}

}