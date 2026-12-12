package br.com.biblioteca.domain.model;

public record Leitor(int id, String nome, String email, String telefone) {
    public Leitor {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Informe o nome do leitor.");
        nome = nome.trim();
        email = email == null ? "" : email.trim();
        telefone = telefone == null ? "" : telefone.trim();
    }
}
