package model;

public class Servico {
    private int id;
    private String nome;
    private double preco;
    private CategoriaServico categoria;

    private static int contadorId = 1;

    public Servico(String nome, double preco, CategoriaServico categoria) {
        this.id = contadorId++;
        this.nome = nome;
        this.preco = preco;
        this.categoria = categoria;
    }
    
    // --- Getters ---
    public int getId() { return id; }
    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public CategoriaServico getCategoria() { return categoria; }
    

    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public void setPreco(double preco) {
        this.preco = preco;
    }
    
    public void setCategoria(CategoriaServico categoria) {
        this.categoria = categoria;
    }
    
    // --- Fim dos Setters ---

    @Override
    public String toString() {
        // Polimorfismo
        return String.format("%s - R$ %.2f", getNome(), getPreco());
    }
    
    //Necessário para JComboBox e JList funcionarem corretamente
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Servico that = (Servico) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }
}