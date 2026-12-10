package com.barbearia.gilberto.dto;

import java.time.LocalDateTime;

public record AgendaHojeDTO(
        Integer id,
        String nomeProfissional,
        String nomeCliente,
        String nomeServico,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String status
) {
}