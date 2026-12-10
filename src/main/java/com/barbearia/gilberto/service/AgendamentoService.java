package com.barbearia.gilberto.service;

import com.barbearia.gilberto.dto.AgendaHojeDTO;
import com.barbearia.gilberto.model.Usuario;
import com.barbearia.gilberto.model.Profissional;
import com.barbearia.gilberto.repository.UsuarioRepository;
import com.barbearia.gilberto.repository.ProfissionalRepository;

import java.time.LocalTime;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

import com.barbearia.gilberto.model.HorarioTrabalho;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

import com.barbearia.gilberto.exception.HorarioIndisponivelException;
import com.barbearia.gilberto.model.Agendamento;
import com.barbearia.gilberto.model.Servico;
import com.barbearia.gilberto.repository.AgendamentoRepository;
import com.barbearia.gilberto.repository.ServicoRepository;

@Service
public class AgendamentoService {

    private static final ZoneId ZONA_BRASIL =
            ZoneId.of("America/Sao_Paulo");

    @Autowired
    private HorarioTrabalhoService horarioTrabalhoService;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    // Criar agendamento usando o usuário autenticado pelo JWT
    public Agendamento salvarAgendamento(
            Agendamento agendamento,
            String email) {

        System.out.println("========== DIAGNÓSTICO DE AGENDAMENTO ==========");
        System.out.println("Horário escolhido: " + agendamento.getDataHoraInicio());
        System.out.println("Horário atual de Brasília: " + LocalDateTime.now(ZONA_BRASIL));
        System.out.println("Fuso utilizado: " + ZONA_BRASIL);
        System.out.println("=================================================");

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Usuário não encontrado")
                );

        agendamento.setUsuarioId(usuario.getId());

        Optional<Servico> servicoEncontrado =
                servicoRepository.findById(agendamento.getServicoId());

        Servico servico = servicoEncontrado.orElseThrow(
                () -> new RuntimeException("Serviço não encontrado")
        );

        LocalDateTime dataHoraInicio = agendamento.getDataHoraInicio();

        LocalDateTime agora = LocalDateTime.now(ZONA_BRASIL);

        if (dataHoraInicio.isBefore(agora)) {
            throw new IllegalArgumentException(
                    "Não é possível agendar para uma data passada!"
            );
        }

        LocalDateTime dataHoraFim =
                dataHoraInicio.plusMinutes(servico.getDuracaoMinutos());

        int diaSemana = dataHoraInicio.getDayOfWeek().getValue();

        List<HorarioTrabalho> horariosTrabalho =
                horarioTrabalhoService.buscarPorProfissionalEDia(
                        agendamento.getProfissionalId(),
                        diaSemana
                );

        boolean dentroDoExpediente = horariosTrabalho.stream().anyMatch(horario -> {

            LocalDateTime inicioExpediente =
                    dataHoraInicio.toLocalDate().atTime(horario.getHoraInicio());

            LocalDateTime fimExpediente =
                    dataHoraInicio.toLocalDate().atTime(horario.getHorafim());

            return !dataHoraInicio.isBefore(inicioExpediente)
                    && !dataHoraFim.isAfter(fimExpediente);
        });

        if (!dentroDoExpediente) {
            throw new HorarioIndisponivelException(
                    "Horário fora do expediente do profissional!"
            );
        }

        agendamento.setDataHoraFim(dataHoraFim);

        boolean horarioOcupado =
                agendamentoRepository
                        .existsByProfissionalIdAndStatusNotAndDataHoraInicioBeforeAndDataHoraFimAfter(
                                agendamento.getProfissionalId(),
                                "CANCELADO",
                                dataHoraFim,
                                dataHoraInicio
                        );

        if (horarioOcupado) {
            throw new HorarioIndisponivelException(
                    "Horário indisponível para este profissional!"
            );
        }

        agendamento.setStatus("AGENDADO");

        return agendamentoRepository.save(agendamento);
    }

    public List<LocalTime> bucarAgendamentosDoDia(
            Integer profissionalId,
            LocalDate data,
            Integer servicoId) {

        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(23, 59, 59);

        int diaSemana = data.getDayOfWeek().getValue();

        Optional<Servico> servicoEncontrado =
                servicoRepository.findById(servicoId);

        Servico servico = servicoEncontrado.orElseThrow(
                () -> new RuntimeException("Serviço não encontrado")
        );

        int duracaoMinutos = servico.getDuracaoMinutos();

        List<HorarioTrabalho> horariosTrabalho =
                horarioTrabalhoService.buscarPorProfissionalEDia(
                        profissionalId, diaSemana
                );

        System.out.println(
                "Quantidade de horários de trabalho: " + horariosTrabalho.size()
        );

        List<Agendamento> agendamentos =
                agendamentoRepository.findByProfissionalIdAndDataHoraInicioBetween(
                        profissionalId, inicio, fim
                );

        List<LocalTime> horariosDisponiveis = new ArrayList<>();

        for (HorarioTrabalho horarioTrabalho : horariosTrabalho) {

            LocalTime horaInicio = horarioTrabalho.getHoraInicio();
            LocalTime horaFim = horarioTrabalho.getHorafim();

            while (!horaInicio.plusMinutes(duracaoMinutos).isAfter(horaFim)) {

                boolean horarioOcupado = false;

                LocalTime inicioCandidato = horaInicio;

                LocalTime fimCandidato =
                        horaInicio.plusMinutes(duracaoMinutos);

                for (Agendamento agendamento : agendamentos) {

                    if ("CANCELADO".equals(agendamento.getStatus())) {
                        continue;
                    }

                    LocalTime inicioAgendamento =
                            agendamento.getDataHoraInicio().toLocalTime();

                    LocalTime fimAgendamento =
                            agendamento.getDataHoraFim().toLocalTime();

                    boolean existeConflito =
                            inicioCandidato.isBefore(fimAgendamento)
                            && fimCandidato.isAfter(inicioAgendamento);

                    if (existeConflito) {
                        horarioOcupado = true;
                        break;
                    }
                }

                if (!horarioOcupado) {
                    horariosDisponiveis.add(inicioCandidato);
                }

                horaInicio = horaInicio.plusMinutes(30);
            }
        }

        System.out.println("Horários disponíveis: " + horariosDisponiveis);

        return horariosDisponiveis;
    }

    // Busca os agendamentos pelo usuário autenticado
    public List<Agendamento> buscarPorUsuarioAutenticado(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Usuário não encontrado")
                );

        return agendamentoRepository.findByUsuarioId(usuario.getId());
    }

    // Método antigo mantido
    public List<Agendamento> buscarPorUsuario(Integer usuarioId) {

        return agendamentoRepository.findByUsuarioId(usuarioId);
    }

    // Verifica se o agendamento pertence ao usuário autenticado
    private Agendamento buscarAgendamentoDoUsuario(
            Integer agendamentoId,
            String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Usuário não encontrado")
                );

        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(
                        () -> new RuntimeException("Agendamento não encontrado")
                );

        if (!Objects.equals(agendamento.getUsuarioId(), usuario.getId())) {
            throw new AccessDeniedException(
                    "Você não tem permissão para alterar este agendamento!"
            );
        }

        return agendamento;
    }

    // Cancelar agendamento verificando o proprietário
    public void cancelarAgendamendo(
            Integer agendamentoId,
            String email) {

        Agendamento agendamento =
                buscarAgendamentoDoUsuario(agendamentoId, email);

        if (!"AGENDADO".equals(agendamento.getStatus())) {
            throw new IllegalArgumentException(
                    "Somente agendamentos ativos podem ser cancelados!"
            );
        }

        agendamento.setStatus("CANCELADO");

        agendamentoRepository.save(agendamento);
    }

    // Remarcar agendamento verificando o proprietário
    public Agendamento remarcarAgendamento(
            Integer agendamentoId,
            LocalDateTime novaDataHoraInicio,
            String email) {

        Agendamento agendamento =
                buscarAgendamentoDoUsuario(agendamentoId, email);

        if (!"AGENDADO".equals(agendamento.getStatus())) {
            throw new IllegalArgumentException(
                    "Somente agendamentos ativos podem ser remarcados!"
            );
        }

        LocalDateTime agora = LocalDateTime.now(ZONA_BRASIL);

        if (novaDataHoraInicio.isBefore(agora)) {
            throw new IllegalArgumentException(
                    "Não é possível remarcar para uma data ou horário passado!"
            );
        }

        Servico servico = servicoRepository.findById(agendamento.getServicoId())
                .orElseThrow(
                        () -> new RuntimeException("Serviço não encontrado")
                );

        LocalDateTime novaDataHoraFim =
                novaDataHoraInicio.plusMinutes(servico.getDuracaoMinutos());

        int diaSemana = novaDataHoraInicio.getDayOfWeek().getValue();

        List<HorarioTrabalho> horariosTrabalho =
                horarioTrabalhoService.buscarPorProfissionalEDia(
                        agendamento.getProfissionalId(),
                        diaSemana
                );

        boolean dentroDoExpediente = horariosTrabalho.stream().anyMatch(horario -> {

            LocalDateTime inicioExpediente =
                    novaDataHoraInicio.toLocalDate().atTime(horario.getHoraInicio());

            LocalDateTime fimExpediente =
                    novaDataHoraInicio.toLocalDate().atTime(horario.getHorafim());

            return !novaDataHoraInicio.isBefore(inicioExpediente)
                    && !novaDataHoraFim.isAfter(fimExpediente);
        });

        if (!dentroDoExpediente) {
            throw new HorarioIndisponivelException(
                    "O horário escolhido está fora do expediente do profissional!"
            );
        }

        boolean horarioOcupado =
                agendamentoRepository
                        .existsByProfissionalIdAndIdNotAndStatusNotAndDataHoraInicioBeforeAndDataHoraFimAfter(
                                agendamento.getProfissionalId(),
                                agendamentoId,
                                "CANCELADO",
                                novaDataHoraFim,
                                novaDataHoraInicio
                        );

        if (horarioOcupado) {
            throw new HorarioIndisponivelException(
                    "Horário indisponível para este profissional!"
            );
        }

        agendamento.setDataHoraInicio(novaDataHoraInicio);
        agendamento.setDataHoraFim(novaDataHoraFim);

        return agendamentoRepository.save(agendamento);
    }

    public List<Agendamento> buscarAgendamentosDoDia() {

        LocalDate hoje = LocalDate.now(ZONA_BRASIL);

        LocalDateTime inicio = hoje.atStartOfDay();
        LocalDateTime fim = hoje.atTime(23, 59, 59);

        return agendamentoRepository.findByDataHoraInicioBetween(
                inicio,
                fim
        );
    }

    public BigDecimal calcularFaturamentoPrevistoHoje() {

        BigDecimal total = BigDecimal.ZERO;

        List<Agendamento> agendamentos = buscarAgendamentosDoDia();

        for (Agendamento agendamento : agendamentos) {

            if ("CANCELADO".equals(agendamento.getStatus())) {
                continue;
            }

            Servico servico = servicoRepository.findById(agendamento.getServicoId())
                    .orElseThrow(
                            () -> new RuntimeException("Serviço não encontrado")
                    );

            total = total.add(servico.getPreco());
        }

        return total;
    }

    public BigDecimal calcularFaturamentoRealizadoHoje() {

        BigDecimal total = BigDecimal.ZERO;

        List<Agendamento> agendamentos = buscarAgendamentosDoDia();

        for (Agendamento agendamento : agendamentos) {

            if (!"CONCLUIDO".equals(agendamento.getStatus())) {
                continue;
            }

            Servico servico = servicoRepository.findById(agendamento.getServicoId())
                    .orElseThrow(
                            () -> new RuntimeException("Serviço não encontrado")
                    );

            total = total.add(servico.getPreco());
        }

        return total;
    }

    public long contarCancelamentosNoMes() {

        LocalDate hoje = LocalDate.now(ZONA_BRASIL);

        LocalDateTime inicio = hoje.withDayOfMonth(1).atStartOfDay();

        LocalDateTime fim = hoje.plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay()
                .minusNanos(1);

        return agendamentoRepository.countByDataHoraInicioBetweenAndStatus(
                inicio,
                fim,
                "CANCELADO"
        );
    }

    public double calcularPorcentagemCancelamentosNoMes() {

        LocalDate hoje = LocalDate.now(ZONA_BRASIL);

        LocalDateTime inicio = hoje.withDayOfMonth(1).atStartOfDay();

        LocalDateTime fim = hoje.plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay()
                .minusNanos(1);

        long total = agendamentoRepository.countByDataHoraInicioBetween(
                inicio,
                fim
        );

        long cancelados = contarCancelamentosNoMes();

        if (total == 0) {
            return 0;
        }

        return (cancelados * 100.0) / total;
    }

    public List<AgendaHojeDTO> buscarAgendaDeHoje() {

        List<Agendamento> agendamentos = buscarAgendamentosDoDia();

        List<AgendaHojeDTO> agenda = new ArrayList<>();

        for (Agendamento agendamento : agendamentos) {

            Usuario usuario = usuarioRepository.findById(
                    agendamento.getUsuarioId()
            ).orElseThrow(
                    () -> new RuntimeException("Cliente não encontrado")
            );

            Servico servico = servicoRepository.findById(
                    agendamento.getServicoId()
            ).orElseThrow(
                    () -> new RuntimeException("Serviço não encontrado")
            );

            Profissional profissional = profissionalRepository.findById(
                    agendamento.getProfissionalId()
            ).orElseThrow(
                    () -> new RuntimeException("Profissional não encontrado")
            );

            AgendaHojeDTO dto = new AgendaHojeDTO(
                    agendamento.getId(),
                    profissional.getNome(),
                    usuario.getNome(),
                    servico.getNome(),
                    agendamento.getDataHoraInicio(),
                    agendamento.getDataHoraFim(),
                    agendamento.getStatus()
            );

            agenda.add(dto);
        }

        return agenda;
    }

    public Agendamento concluirAgendamento(Integer agendamentoId) {

        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(
                        () -> new RuntimeException("Agendamento não encontrado")
                );

        if (!"AGENDADO".equals(agendamento.getStatus())) {
            throw new IllegalArgumentException(
                    "Somente agendamentos ativos podem ser concluídos!"
            );
        }

        agendamento.setStatus("CONCLUIDO");

        return agendamentoRepository.save(agendamento);
    }
}