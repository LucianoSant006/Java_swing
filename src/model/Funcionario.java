package model;

import java.util.ArrayList;
import java.util.List;

public class Funcionario extends Pessoa { // HERANÇA
    private String cargo;
    private List<CategoriaServico> categoriasAtendidas;

    public Funcionario(String nome, String telefone, String cpf, String cargo) {
        super(nome, telefone, cpf);
        this.cargo = cargo;
        this.categoriasAtendidas = new ArrayList<>();
    }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    
    public void addCategoria(CategoriaServico categoria) {
        this.categoriasAtendidas.add(categoria);
    }
    
    /**
     * NOVO MÉTODO: Necessário para a tela de edição.
     * Limpa a lista de categorias antes de adicionar as novas.
     */
    public void clearCategorias() {
        this.categoriasAtendidas.clear();
    }
    
    public List<CategoriaServico> getCategoriasAtendidas() {
        return categoriasAtendidas;
    }

    /**
     * Verifica se este funcionário atende uma categoria específica.
     */
    public boolean atendeCategoria(CategoriaServico categoria) {
        return this.categoriasAtendidas.contains(categoria);
    }

    @Override
    public String toString() {
        return getNome() + " [" + cargo + "]"; // Polimorfismo
    }
    
    //Necessário para JComboBox e JList funcionarem corretamente
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Funcionario that = (Funcionario) obj;
        return id == that.id; // Compara pelo ID da classe Pessoa
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id); // Usa o ID da classe Pessoa
    }
}