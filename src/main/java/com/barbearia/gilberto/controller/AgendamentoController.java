package com.barbearia.gilberto.controller;

import com.barbearia.gilberto.repository.AgendamentoRepository;
import com.barbearia.gilberto.service.AgendamentoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.barbearia.gilberto.dto.AgendaHojeDTO;
import com.barbearia.gilberto.model.Agendamento;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;

    @Autowired
    private AgendamentoService agendamentoService;

    AgendamentoController(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    // Criar agendamento usando o usuário autenticado
    @PostMapping
    public void criarAgendamento(
            @RequestBody Agendamento agendamento,
            Authentication autenticacao) {

        agendamentoService.salvarAgendamento(
                agendamento,
                autenticacao.getName()
        );
    }

    @GetMapping("/disponibilidade")
    public List<LocalTime> buscarAgendamentosDoDIa(
            @RequestParam Integer profissionalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam Integer servicoId) {

        return agendamentoService.bucarAgendamentosDoDia(
                profissionalId,
                data,
                servicoId
        );
    }

    @GetMapping("/meus-agendamentos/{usuarioId}")
    public List<Agendamento> buscarAgendamentosUsuario(
            @PathVariable Integer usuarioId,
            Authentication autenticacao) {

        return agendamentoService.buscarPorUsuarioAutenticado(
                autenticacao.getName()
        );
    }

    // Cancelar agendamento usando o usuário autenticado
    @PutMapping("/{agendamentoId}")
    public void cancelarAgendamento(
            @PathVariable Integer agendamentoId,
            Authentication autenticacao) {

        agendamentoService.cancelarAgendamendo(
                agendamentoId,
                autenticacao.getName()
        );
    }

    // Remarcar agendamento usando o usuário autenticado
    @PutMapping("/{agendamentoId}/remarcar")
    public void remarcarAgendamento(
            @PathVariable Integer agendamentoId,
            @RequestBody Agendamento dados,
            Authentication autenticacao) {

        agendamentoService.remarcarAgendamento(
                agendamentoId,
                dados.getDataHoraInicio(),
                autenticacao.getName()
        );
    }

    @GetMapping("/hoje")
    public List<Agendamento> buscarAgendamentosDoDia() {
        return agendamentoService.buscarAgendamentosDoDia();
    }

    @GetMapping("/faturamento-previsto")
    public BigDecimal buscarFaturamentoPrevistoHoje() {
        return agendamentoService.calcularFaturamentoPrevistoHoje();
    }

    @GetMapping("/faturamento-realizado")
    public BigDecimal buscarFaturamentoRealizadoHoje() {
        return agendamentoService.calcularFaturamentoRealizadoHoje();
    }

    @GetMapping("/cancelamentos-mes")
    public long contarCancelamentosNoMes() {
        return agendamentoService.contarCancelamentosNoMes();
    }

    @GetMapping("/porcentagem-cancelamentos-mes")
    public double calcularPorcentagemCancelamentosNoMes() {
        return agendamentoService.calcularPorcentagemCancelamentosNoMes();
    }

    @GetMapping("/agenda-hoje")
    public List<AgendaHojeDTO> buscarAgendaDeHoje() {
        return agendamentoService.buscarAgendaDeHoje();
    }

    @PutMapping("/{agendamentoId}/concluir")
    public Agendamento concluirAgendamento(
            @PathVariable Integer agendamentoId) {

        return agendamentoService.concluirAgendamento(agendamentoId);
    }
}