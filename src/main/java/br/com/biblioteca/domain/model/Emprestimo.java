package br.com.biblioteca.domain.model;

import java.time.LocalDate;

public record Emprestimo(int id, Livro livro, Leitor leitor, LocalDate dataEmprestimo,
                         LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao) {
    public Emprestimo {
        if (livro == null || leitor == null) throw new IllegalArgumentException("Selecione um livro e um leitor.");
        if (dataEmprestimo == null || dataPrevistaDevolucao == null
                || dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A devolução prevista deve ser igual ou posterior à retirada.");
        }
        if (dataDevolucao != null && dataDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A devolução não pode ser anterior à retirada.");
        }
    }

    public boolean ativo() { return dataDevolucao == null; }

    public Emprestimo devolverEm(LocalDate data) {
        if (!ativo()) throw new IllegalStateException("Este empréstimo já foi devolvido.");
        if (data == null || data.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A devolução não pode ser anterior à retirada.");
        }
        return new Emprestimo(id, livro.comDisponibilidade(true), leitor,
                dataEmprestimo, dataPrevistaDevolucao, data);
    }
}
