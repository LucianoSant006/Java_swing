package repository;

import model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Banco {

    private static Banco instance;
    private String nomeDaMarca = "Barbearia VIP Gestão";

    private List<Cliente> clientes;
    private List<Funcionario> funcionarios;
    private List<CategoriaServico> categorias;
    private List<Servico> servicos;
    private List<Agendamento> agendamentos;

    private Banco() {
        clientes = new ArrayList<>();
        funcionarios = new ArrayList<>();
        categorias = new ArrayList<>();
        servicos = new ArrayList<>();
        agendamentos = new ArrayList<>();
        popularDados();
    }

    public static synchronized Banco getInstance() {
        if (instance == null) {
            instance = new Banco();
        }
        return instance;
    }
    
    public String getNomeDaMarca() {
        return this.nomeDaMarca;
    }

    private void popularDados() {
        // --- 1. Criar Categorias ---
        CategoriaServico catBarbearia = new CategoriaServico("Barbearia");
        CategoriaServico catManicure = new CategoriaServico("Manicure/Pedicure");
        CategoriaServico catEstetica = new CategoriaServico("Estética Facial");
        CategoriaServico catDepilacao = new CategoriaServico("Depilação");
        addCategoria(catBarbearia);
        addCategoria(catManicure);
        addCategoria(catEstetica);
        addCategoria(catDepilacao);

        // --- 2. Criar Serviços ---
        Servico sCorte = new Servico("Corte Masculino", 50.00, catBarbearia);
        Servico sBarba = new Servico("Barba Completa", 35.00, catBarbearia);
        Servico sCorteBarba = new Servico("Corte + Barba", 80.00, catBarbearia);
        Servico sPeMao = new Servico("Pé e Mão", 45.00, catManicure);
        Servico sSpaPes = new Servico("Spa dos Pés", 60.00, catManicure);
        Servico sLimpezaPele = new Servico("Limpeza de Pele", 120.00, catEstetica);
        Servico sHidratacao = new Servico("Hidratação Facial", 90.00, catEstetica);
        Servico sDepilAxila = new Servico("Depilação (Axila)", 30.00, catDepilacao);
        
        addServico(sCorte);
        addServico(sBarba);
        addServico(sCorteBarba);
        addServico(sPeMao);
        addServico(sSpaPes);
        addServico(sLimpezaPele);
        addServico(sHidratacao);
        addServico(sDepilAxila);

        // --- 3. Criar Funcionários e associar categorias ---
        Funcionario f1 = new Funcionario("Carlos Souza", "11955554444", "111.222.333-44", "Barbeiro Sênior");
        f1.addCategoria(catBarbearia);
        addFuncionario(f1);

        Funcionario f2 = new Funcionario("Roberto Alves", "11911112222", "555.666.777-88", "Barbeiro Júnior");
        f2.addCategoria(catBarbearia);
        addFuncionario(f2);
        
        Funcionario f3 = new Funcionario("Diana Moreira", "11944443333", "888.999.000-11", "Manicure");
        f3.addCategoria(catManicure);
        addFuncionario(f3);
        
        Funcionario f4 = new Funcionario("Fernanda Lima", "11922223333", "222.333.444-55", "Esteticista");
        f4.addCategoria(catEstetica);
        f4.addCategoria(catDepilacao);
        addFuncionario(f4);
        
        Funcionario f5 = new Funcionario("Lucas Mendes", "11966667777", "666.777.888-99", "Manicure/Pedicure");
        f5.addCategoria(catManicure);
        addFuncionario(f5);

        // --- 4. Criar Clientes ---
        Cliente c1 = new Cliente("Ana Silva", "11988887777", "123.456.789-00", "ana.silva@email.com");
        Cliente c2 = new Cliente("Bruno Costa", "21977776666", "098.765.432-11", "bruno.c@email.com");
        Cliente c3 = new Cliente("Marcos Paulo", "11912345678", "111.222.333-11", "marcos.p@email.com");
        Cliente c4 = new Cliente("Beatriz Pinheiro", "31987654321", "444.555.666-77", "bia.pinheiro@email.com");
        Cliente c5 = new Cliente("Thiago Magalhães", "41999998888", "777.888.999-00", "thiago.m@email.com");
        Cliente c6 = new Cliente("Larissa Franco", "51977771111", "222.555.888-11", "lari.franco@email.com");
        
        addCliente(c1);
        addCliente(c2);
        addCliente(c3);
        addCliente(c4);
        addCliente(c5);
        addCliente(c6);
        
        // --- 5. Criar Agendamentos (Simulação) ---
        LocalDateTime agora = LocalDateTime.now();
        
        // Agendamentos Futuros (Aba Agenda)
        Agendamento ag1 = new Agendamento(c1, f1, sCorte, agora.plusHours(2).withMinute(0).withSecond(0));
        Agendamento ag2 = new Agendamento(c3, f4, sLimpezaPele, agora.plusHours(4).withMinute(30).withSecond(0));
        Agendamento ag3 = new Agendamento(c2, f3, sPeMao, agora.plusDays(1).withHour(10).withMinute(0).withSecond(0));
        Agendamento ag4 = new Agendamento(c4, f1, sCorteBarba, agora.plusDays(1).withHour(14).withMinute(0).withSecond(0));
        Agendamento ag5 = new Agendamento(c5, f5, sSpaPes, agora.plusDays(2).withHour(11).withMinute(0).withSecond(0));
        Agendamento ag6 = new Agendamento(c6, f4, sDepilAxila, agora.plusDays(3).withHour(16).withMinute(0).withSecond(0));
        
        addAgendamento(ag1);
        addAgendamento(ag2);
        addAgendamento(ag3);
        addAgendamento(ag4);
        addAgendamento(ag5);
        addAgendamento(ag6);
        
        // Agendamentos Passados (Aba Histórico e Dashboard)
        Agendamento ag7 = new Agendamento(c1, f2, sBarba, agora.minusDays(1).withHour(11).withMinute(0).withSecond(0));
        ag7.setStatus(StatusAgendamento.CONCLUIDO);
        
        Agendamento ag8 = new Agendamento(c4, f3, sPeMao, agora.minusDays(2).withHour(15).withMinute(30).withSecond(0));
        ag8.setStatus(StatusAgendamento.CONCLUIDO);
        
        Agendamento ag9 = new Agendamento(c5, f1, sCorte, agora.minusDays(3).withHour(17).withMinute(0).withSecond(0));
        ag9.setStatus(StatusAgendamento.CONCLUIDO);

        Agendamento ag10 = new Agendamento(c2, f4, sHidratacao, agora.minusDays(1).withHour(9).withMinute(0).withSecond(0));
        ag10.setStatus(StatusAgendamento.CANCELADO);
        
        Agendamento ag11 = new Agendamento(c3, f1, sCorteBarba, agora.minusMonths(1).withHour(10).withMinute(0).withSecond(0));
        ag11.setStatus(StatusAgendamento.CONCLUIDO);

        addAgendamento(ag7);
        addAgendamento(ag8);
        addAgendamento(ag9);
        addAgendamento(ag10);
        addAgendamento(ag11);
    }

    // --- Métodos de Acesso (Getters) ---
    public List<Cliente> getClientes() { return clientes; }
    public List<Funcionario> getFuncionarios() { return funcionarios; }
    public List<CategoriaServico> getCategorias() { return categorias; }
    public List<Servico> getServicos() { return servicos; }
    public List<Agendamento> getAgendamentos() { return agendamentos; }
    public void addAgendamento(Agendamento agendamento) { this.agendamentos.add(agendamento); }

    // --- CRUD Clientes ---
    public void addCliente(Cliente cliente) { this.clientes.add(cliente); }
    public void removeCliente(Cliente cliente) { this.clientes.remove(cliente); }
    public void updateCliente(Cliente cliente) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == cliente.getId()) {
                clientes.set(i, cliente); // Substitui o objeto antigo pelo novo
                return;
            }
        }
    }
    public Optional<Cliente> getClienteById(int id) {
        return clientes.stream().filter(c -> c.getId() == id).findFirst();
    }
    
    // --- CRUD Funcionários (MÉTODOS COMPLETADOS) ---
    public void addFuncionario(Funcionario func) { this.funcionarios.add(func); }
    public void removeFuncionario(Funcionario func) { this.funcionarios.remove(func); }
    public void updateFuncionario(Funcionario func) {
        for (int i = 0; i < funcionarios.size(); i++) {
            if (funcionarios.get(i).getId() == func.getId()) {
                funcionarios.set(i, func);
                return;
            }
        }
    }
    
    // --- CRUD Serviços (MÉTODOS COMPLETADOS) ---
    public void addServico(Servico servico) { this.servicos.add(servico); }
    public void removeServico(Servico servico) { this.servicos.remove(servico); }
    public void updateServico(Servico servico) {
        for (int i = 0; i < servicos.size(); i++) {
            if (servicos.get(i).getId() == servico.getId()) {
                servicos.set(i, servico);
                return;
            }
        }
    }
    
    // --- CRUD Categorias (MÉTODOS COMPLETADOS) ---
    public void addCategoria(CategoriaServico cat) { this.categorias.add(cat); }
    public void removeCategoria(CategoriaServico cat) { this.categorias.remove(cat); }
    public void updateCategoria(CategoriaServico cat) {
         for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).getId() == cat.getId()) {
                categorias.set(i, cat);
                return;
            }
        }
    }
}