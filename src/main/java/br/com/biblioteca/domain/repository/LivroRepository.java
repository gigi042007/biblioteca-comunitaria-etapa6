package br.com.biblioteca.domain.repository;

import br.com.biblioteca.domain.model.Livro;
import java.util.List;

public interface LivroRepository {
    List<Livro> listarLivros();
    List<Livro> listarLivrosDisponiveis();
    Livro buscarLivro(int id);
    Livro cadastrarLivro(Livro livro);
    void atualizarLivro(Livro livro);
}
