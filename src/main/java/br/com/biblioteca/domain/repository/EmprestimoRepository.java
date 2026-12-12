package br.com.biblioteca.domain.repository;

import br.com.biblioteca.domain.model.Emprestimo;
import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository {
    List<Emprestimo> listarEmprestimos();
    Emprestimo buscarEmprestimo(int id);
    Emprestimo cadastrarEmprestimo(int leitorId, int livroId, LocalDate inicio, LocalDate prevista);
    void registrarDevolucao(int emprestimoId, LocalDate data);
}
