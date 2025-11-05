package model;

public class CategoriaServico {
    private int id;
    private String nome;

    private static int contadorId = 1;

    public CategoriaServico(String nome) {
        this.id = contadorId++;
        this.nome = nome;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }

    @Override
    public String toString() {
        return getNome(); // Polimorfismo
    }
    
    
    //Necessário para JComboBox funcionar corretamente
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CategoriaServico that = (CategoriaServico) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }

	public void setNome(String nome) {
		this.nome = nome;
	}

	
}
