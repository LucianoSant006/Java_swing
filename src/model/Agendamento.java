package model;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Agendamento {
    private int id;
    private Cliente cliente;
    private Funcionario funcionario;
    private Servico servico;
    private LocalDateTime dataHora;
    // ROBUSTO: Adicionado status
    private StatusAgendamento status;

    private static int contadorId = 1;

    public Agendamento(Cliente cliente, Funcionario funcionario, Servico servico, LocalDateTime dataHora) {
        this.id = contadorId++;
        this.cliente = cliente;
        this.funcionario = funcionario;
        this.servico = servico;
        this.dataHora = dataHora;
        this.status = StatusAgendamento.PENDENTE; // Status inicial
    }

    // Getters
    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Funcionario getFuncionario() { return funcionario; }
    public Servico getServico() { return servico; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusAgendamento getStatus() { return status; }

    // ROBUSTO: Métodos para alterar o status
    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }
    
    public String getDataHoraFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
