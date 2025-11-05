package controller;


import model.Agendamento;
import model.Cliente;
import model.Funcionario;
import model.Servico;
import model.StatusAgendamento;
import repository.Banco;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AgendamentoController {

    private Banco banco;
    private DateTimeFormatter formatterData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DateTimeFormatter formatterDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public AgendamentoController() {
        this.banco = Banco.getInstance();
    }
    
    /**
     * MODIFICADO: Busca agendamentos com filtros de Múltiplos Status e Data.
     */
    public List<Agendamento> buscarAgendamentos(List<StatusAgendamento> statusList, String dataInicioStr, String dataFimStr) {
        
        LocalDate dataInicio = null;
        LocalDate dataFim = null;

        // Tenta converter as datas do filtro
        try {
            if (dataInicioStr != null && !dataInicioStr.trim().isEmpty()) {
                dataInicio = LocalDate.parse(dataInicioStr, formatterData);
            }
        } catch (DateTimeParseException e) { /* Ignora data inválida */ }
        
        try {
            if (dataFimStr != null && !dataFimStr.trim().isEmpty()) {
                dataFim = LocalDate.parse(dataFimStr, formatterData);
            }
        } catch (DateTimeParseException e) { /* Ignora data inválida */ }

        // Cria o stream base
        Stream<Agendamento> stream = banco.getAgendamentos().stream();

        // 1. Filtra por Status (se a lista não for nula ou vazia)
        if (statusList != null && !statusList.isEmpty()) {
            stream = stream.filter(a -> statusList.contains(a.getStatus()));
        }

        // 2. Filtra por Data de Início
        if (dataInicio != null) {
            LocalDate finalDataInicio = dataInicio;
            stream = stream.filter(a -> !a.getDataHora().toLocalDate().isBefore(finalDataInicio));
        }
        
        // 3. Filtra por Data de Fim
        if (dataFim != null) {
            LocalDate finalDataFim = dataFim;
            stream = stream.filter(a -> !a.getDataHora().toLocalDate().isAfter(finalDataFim));
        }
        
        // Retorna a lista
        return stream.sorted((a1, a2) -> a1.getDataHora().compareTo(a2.getDataHora()))
                     .collect(Collectors.toList());
    }

    /**
     * Salva um novo agendamento (lógica de negócio).
     */
    public void salvarAgendamento(Cliente cliente, Funcionario funcionario, Servico servico, String dataHoraTexto) 
            throws Exception { 

        if (cliente == null || funcionario == null || servico == null || dataHoraTexto.trim().isEmpty()) {
            throw new Exception("Todos os campos são obrigatórios!");
        }
        
        LocalDateTime dataHora;
        try {
            dataHora = LocalDateTime.parse(dataHoraTexto, formatterDataHora);
        } catch (DateTimeParseException e) {
            throw new Exception("Formato de data e hora inválido. Use dd/MM/aaaa HH:mm.");
        }
        
        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new Exception("A data do agendamento não pode ser no passado.");
        }
        
        for (Agendamento ag : banco.getAgendamentos()) {
            if(ag.getFuncionario().equals(funcionario) && 
               ag.getDataHora().equals(dataHora) &&
               ag.getStatus() == StatusAgendamento.PENDENTE) {
                throw new Exception("Este profissional já possui um agendamento neste horário.");
            }
        }

        Agendamento novoAgendamento = new Agendamento(cliente, funcionario, servico, dataHora);
        banco.addAgendamento(novoAgendamento);
    }
    
    public void cancelarAgendamento(Agendamento agendamento) throws Exception {
        if (agendamento.getStatus() != StatusAgendamento.PENDENTE) {
            throw new Exception("Apenas agendamentos PENDENTES podem ser cancelados.");
        }
        agendamento.setStatus(StatusAgendamento.CANCELADO);
    }
    
    public void finalizarAgendamento(Agendamento agendamento) throws Exception {
        if (agendamento.getStatus() != StatusAgendamento.PENDENTE) {
            throw new Exception("Apenas agendamentos PENDENTES podem ser finalizados.");
        }
        agendamento.setStatus(StatusAgendamento.CONCLUIDO);
    }
    
    
    // --- NOVO: Métodos para o Dashboard ("Soma") ---
    
    public long getContagemPendentes() {
        return banco.getAgendamentos().stream()
                .filter(a -> a.getStatus() == StatusAgendamento.PENDENTE)
                .count();
    }
    
    public long getContagemPendentesHoje() {
        LocalDate hoje = LocalDate.now();
        return banco.getAgendamentos().stream()
                .filter(a -> a.getStatus() == StatusAgendamento.PENDENTE && 
                              a.getDataHora().toLocalDate().equals(hoje))
                .count();
    }
    
    public Map<String, Double> getEstatisticasMesAtual() {
        YearMonth mesAtual = YearMonth.now();
        
        double valorTotal = banco.getAgendamentos().stream()
                .filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO &&
                              YearMonth.from(a.getDataHora()).equals(mesAtual))
                .mapToDouble(a -> a.getServico().getPreco())
                .sum();
                
        long totalConcluidos = banco.getAgendamentos().stream()
                .filter(a -> a.getStatus() == StatusAgendamento.CONCLUIDO &&
                              YearMonth.from(a.getDataHora()).equals(mesAtual))
                .count();
                
        return Map.of("valorTotal", valorTotal, "totalConcluidos", (double)totalConcluidos);
    }
public void removerCliente(Cliente cliente) throws Exception {
        
        // *** ESTA É A REGRA DE NEGÓCIO ***
        // 1. Procura em TODOS os agendamentos se algum deles
        //    pertence ao cliente que estamos tentando excluir.
        boolean temAgendamento = banco.getAgendamentos().stream()
                .anyMatch(a -> a.getCliente().equals(cliente));
        
        // 2. Se ele tem histórico...
        if (temAgendamento) {
            // 3. Lança uma Exceção (um erro) com a mensagem para o usuário.
            throw new Exception("Não é possível excluir um cliente que possui agendamentos (histórico).");
        }
        
        // 4. Se passou na validação (não tem agendamentos),
        //    manda o Repositório (Banco) remover o cliente.
        banco.removeCliente(cliente);
    }
}

