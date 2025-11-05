package model;


public abstract class Pessoa {
    protected int id;
    protected String nome;
    protected String telefone;
    protected String cpf; // ROBUSTO: Adicionado mais um campo comum

    private static int contadorId = 1;

    public Pessoa(String nome, String telefone, String cpf) {
        this.id = contadorId++;
        this.nome = nome;
        this.telefone = telefone;
        this.cpf = cpf;
    }

    // Getters e Setters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    @Override
    public String toString() {
        return getNome(); // Polimorfismo
    }
}