package com.barbearia.gilberto.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

private final JwtAuthenticationFilter jwtAuthenticationFilter;

public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
}

@Bean
public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration configuracao = new CorsConfiguration();

    configuracao.setAllowedOrigins(
        List.of("http://localhost:4200","https://sistema-barbearia-gilberto.vercel.app")
    );

    configuracao.setAllowedMethods(
        List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
    );

    configuracao.setAllowedHeaders(
        List.of("Authorization", "Content-Type")
    );

    configuracao.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource origem =
        new UrlBasedCorsConfigurationSource();

    origem.registerCorsConfiguration("/**", configuracao);

    return origem;
}

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))

        .csrf(AbstractHttpConfigurer::disable)

        .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )

        .authorizeHttpRequests(auth -> auth

            // Cadastro e login públicos
            .requestMatchers(
                HttpMethod.POST,
                "/api/usuarios",
                "/api/usuarios/login"
            ).permitAll()

            // Consultas públicas
            .requestMatchers("/api/servicos/**").permitAll()
            .requestMatchers("/api/profissionais/**").permitAll()

            .requestMatchers(
                HttpMethod.GET,
                "/api/agendamentos/disponibilidade"
            ).permitAll()

            // Somente ADMIN pode listar todos os usuários
            .requestMatchers(
                HttpMethod.GET,
                "/api/usuarios"
            ).hasRole("ADMIN")

            // Consultas administrativas de usuários
            .requestMatchers(
                "/api/usuarios/total-clientes",
                "/api/usuarios/novos-clientes-mes"
            ).hasRole("ADMIN")

            // Consultas administrativas de agendamentos
            .requestMatchers(
                "/api/agendamentos/hoje",
                "/api/agendamentos/faturamento-previsto",
                "/api/agendamentos/faturamento-realizado",
                "/api/agendamentos/cancelamentos-mes",
                "/api/agendamentos/porcentagem-cancelamentos-mes",
                "/api/agendamentos/agenda-hoje"
            ).hasRole("ADMIN")

            // Somente ADMIN pode concluir agendamentos
            .requestMatchers(
                HttpMethod.PUT,
                "/api/agendamentos/*/concluir"
            ).hasRole("ADMIN")

            // Cliente e administrador podem criar agendamentos
            .requestMatchers(
                HttpMethod.POST,
                "/api/agendamentos"
            ).hasAnyRole("CLIENTE", "ADMIN")

            // Demais operações de agendamento exigem autenticação
            .requestMatchers("/api/agendamentos/**").authenticated()

            // Demais rotas exigem autenticação
            .anyRequest().authenticated()
        )

        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        );

    return http.build();
}

}
