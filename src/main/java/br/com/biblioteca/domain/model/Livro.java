package br.com.biblioteca.domain.model;

public record Livro(int id, String titulo, String autor, String isbn, boolean disponivel) {
    public Livro {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Informe o título do livro.");
        if (autor == null || autor.isBlank()) throw new IllegalArgumentException("Informe o autor do livro.");
        titulo = titulo.trim();
        autor = autor.trim();
        isbn = isbn == null ? "" : isbn.trim();
    }

    public Livro comDisponibilidade(boolean valor) {
        return new Livro(id, titulo, autor, isbn, valor);
    }
}
