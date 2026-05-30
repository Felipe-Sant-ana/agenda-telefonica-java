package model;

// Classe que representa a entidade Contato no sistema
public class Contato {

    private int id;
    private String nome;
    private String telefone;
    private String email;

    // Construtor usado ao buscar do banco de dados (quando id existe)
    public Contato(int id, String nome, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    // Construtor usado ao criar um novo contato (quando id não existe ainda)
    public Contato(String nome, String telefone, String email) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Método: usado para exibir o contato como texto
    @Override
    public String toString() {
        return nome + " | " + telefone + " | " + email;
    }
}