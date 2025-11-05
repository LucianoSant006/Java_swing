package model;


public class Cliente extends Pessoa { // HERANÇA
    private String email;

    public Cliente(String nome, String telefone, String cpf, String email) {
        super(nome, telefone, cpf);
        this.email = email;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
