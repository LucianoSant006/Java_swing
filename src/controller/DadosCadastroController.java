package controller;

import model.*; // Importa todos os models
import repository.Banco;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MODIFICADO: Agora inclui métodos de CRUD para todas as entidades.
 */
public class DadosCadastroController {
    
    private Banco banco;

    public DadosCadastroController() {
        this.banco = Banco.getInstance();
    }
    
    // Getter para o nome da marca
    public String getNomeDaMarca() {
        return banco.getNomeDaMarca();
    }
    
    // --- Buscas para Combos e Listas ---
    public List<Cliente> buscarClientes() { return banco.getClientes(); }
    public List<Funcionario> buscarFuncionarios() { return banco.getFuncionarios(); }
    public List<CategoriaServico> buscarCategorias() { return banco.getCategorias(); }
    public List<Servico> buscarServicos() { return banco.getServicos(); }
    
    public List<Servico> buscarServicosPorCategoria(CategoriaServico categoria) {
        if (categoria == null) return banco.getServicos();
        return banco.getServicos().stream()
                .filter(s -> s.getCategoria().equals(categoria))
                .collect(Collectors.toList());
    }

    public List<Funcionario> buscarFuncionariosPorCategoria(CategoriaServico categoria) {
        if (categoria == null) return banco.getFuncionarios();
        return banco.getFuncionarios().stream()
                .filter(f -> f.atendeCategoria(categoria))
                .collect(Collectors.toList());
    }
    
    // --- CRUD Clientes ---
    
    public void salvarCliente(Cliente cliente) throws Exception {
        if (cliente == null) throw new Exception("Cliente nulo.");
        // Validações
        if (cliente.getNome().trim().isEmpty()) throw new Exception("Nome é obrigatório.");
        if (cliente.getCpf().trim().isEmpty()) throw new Exception("CPF é obrigatório.");
        
        if (cliente.getId() == 0) {
            // Novo Cliente (ID 0 ou não setado)
            banco.addCliente(cliente);
        } else {
            // Atualizando Cliente
            banco.updateCliente(cliente);
        }
    }
    
    public void removerCliente(Cliente cliente) throws Exception {
        // Regra de negócio: não pode excluir cliente com agendamento
        boolean temAgendamento = banco.getAgendamentos().stream()
                .anyMatch(a -> a.getCliente().equals(cliente));
        if (temAgendamento) {
            throw new Exception("Não é possível excluir um cliente que possui agendamentos (histórico).");
        }
        banco.removeCliente(cliente);
    }
    
    // --- CRUD Funcionários (COMPLETO) ---
    
    public void salvarFuncionario(Funcionario func) throws Exception {
        if (func == null) throw new Exception("Funcionário nulo.");
        if (func.getNome().trim().isEmpty()) throw new Exception("Nome é obrigatório.");
        if (func.getCpf().trim().isEmpty()) throw new Exception("CPF é obrigatório.");
        if (func.getCargo().trim().isEmpty()) throw new Exception("Cargo é obrigatório.");
        // Validação da TelaFormFuncionario
        if (func.getCategoriasAtendidas().isEmpty()) throw new Exception("Funcionário deve atender ao menos uma categoria.");

        if (func.getId() == 0) {
            banco.addFuncionario(func);
        } else {
            banco.updateFuncionario(func);
        }
    }
    
    public void removerFuncionario(Funcionario func) throws Exception {
        // Regra de negócio: não pode excluir funcionário com agendamento
        boolean temAgendamento = banco.getAgendamentos().stream()
                .anyMatch(a -> a.getFuncionario().equals(func));
        if (temAgendamento) {
            throw new Exception("Não é possível excluir um funcionário que possui agendamentos (histórico).");
        }
        banco.removeFuncionario(func);
    }
    
    // --- CRUD Serviços (COMPLETO) ---
    
    public void salvarServico(Servico servico) throws Exception {
        if (servico == null) throw new Exception("Serviço nulo.");
        if (servico.getNome().trim().isEmpty()) throw new Exception("Nome é obrigatório.");
        // Validação da TelaFormServico
        if (servico.getPreco() <= 0) throw new Exception("Preço deve ser maior que zero.");
        if (servico.getCategoria() == null) throw new Exception("Categoria é obrigatória.");
        
        if (servico.getId() == 0) {
            banco.addServico(servico);
        } else {
            banco.updateServico(servico);
        }
    }
    
    public void removerServico(Servico servico) throws Exception {
        // Regra de negócio: não pode excluir serviço com agendamento
        boolean temAgendamento = banco.getAgendamentos().stream()
                .anyMatch(a -> a.getServico().equals(servico));
        if (temAgendamento) {
            throw new Exception("Não é possível excluir um serviço que possui agendamentos (histórico).");
        }
        banco.removeServico(servico);
    }
    
    // --- CRUD Categorias (COMPLETO) ---
    
    public void salvarCategoria(CategoriaServico cat) throws Exception {
        if (cat == null) throw new Exception("Categoria nula.");
        // Validação da TelaFormCategoria
        if (cat.getNome().trim().isEmpty()) throw new Exception("Nome é obrigatório.");

        if (cat.getId() == 0) {
            banco.addCategoria(cat);
        } else {
            banco.updateCategoria(cat);
        }
    }
    
    public void removerCategoria(CategoriaServico cat) throws Exception {
        // Regra 1: Verifica se algum serviço usa esta categoria
        boolean servicoUsa = banco.getServicos().stream()
                .anyMatch(s -> s.getCategoria().equals(cat));
        if (servicoUsa) {
            throw new Exception("Não é possível excluir. Esta categoria está em uso por um ou mais SERVIÇOS.");
        }
        
        // Regra 2: Verifica se algum funcionário atende esta categoria
        boolean funcUsa = banco.getFuncionarios().stream()
                .anyMatch(f -> f.atendeCategoria(cat));
        if (funcUsa) {
            throw new Exception("Não é possível excluir. Esta categoria está em uso por um ou mais FUNCIONÁRIOS.");
        }
        
        // Se passou nas duas regras, pode remover
        banco.removeCategoria(cat);
    }
}