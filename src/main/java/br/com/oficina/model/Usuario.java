package br.com.oficina.model;

public class Usuario {
    private int id;
    private String login;
    private String senha;
    private String nome;
    private String perfil; // "ADMIN" ou "FUNCIONARIO"

    public Usuario() {
        this.perfil = "FUNCIONARIO";
    }

    public Usuario(int id, String login, String senha, String nome) {
        this(id, login, senha, nome, "ADMIN");
    }

    public Usuario(int id, String login, String senha, String nome, String perfil) {
        this.id = id;
        this.login = login;
        this.senha = senha;
        this.nome = nome;
        this.perfil = perfil != null ? perfil : "FUNCIONARIO";
    }

    public Usuario(String login, String senha, String nome) {
        this(0, login, senha, nome, "FUNCIONARIO");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(perfil);
    }

    @Override
    public String toString() {
        return nome;
    }
}
