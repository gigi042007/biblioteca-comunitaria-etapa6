package br.com.biblioteca.application;

import br.com.biblioteca.domain.model.Emprestimo;
import br.com.biblioteca.domain.model.Leitor;
import br.com.biblioteca.domain.model.Livro;
import br.com.biblioteca.domain.repository.EmprestimoRepository;
import br.com.biblioteca.domain.repository.LeitorRepository;
import br.com.biblioteca.domain.repository.LivroRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Regras e casos de uso da biblioteca, independentes da interface e do banco. */
public final class BibliotecaService {
    private final LivroRepository livros;
    private final LeitorRepository leitores;
    private final EmprestimoRepository emprestimos;
    private final Clock clock;

    public BibliotecaService(LivroRepository livros, LeitorRepository leitores, EmprestimoRepository emprestimos) {
        this(livros, leitores, emprestimos, Clock.systemDefaultZone());
    }

    public BibliotecaService(LivroRepository livros, LeitorRepository leitores,
                             EmprestimoRepository emprestimos, Clock clock) {
        if (livros == null || leitores == null || emprestimos == null || clock == null) {
            throw new IllegalArgumentException("Repositórios e relógio são obrigatórios.");
        }
        this.livros = livros;
        this.leitores = leitores;
        this.emprestimos = emprestimos;
        this.clock = clock;
    }

    public Livro cadastrarLivro(String titulo, String autor, String isbn) {
        return livros.cadastrarLivro(new Livro(0, titulo, autor, isbn, true));
    }

    public void atualizarLivro(int id, String titulo, String autor, String isbn) {
        Livro atual = livros.buscarLivro(id);
        livros.atualizarLivro(new Livro(id, titulo, autor, isbn, atual.disponivel()));
    }

    public Leitor cadastrarLeitor(String nome, String email, String telefone) {
        return leitores.cadastrarLeitor(new Leitor(0, nome, email, telefone));
    }

    public void atualizarLeitor(int id, String nome, String email, String telefone) {
        leitores.buscarLeitor(id);
        leitores.atualizarLeitor(new Leitor(id, nome, email, telefone));
    }

    public Emprestimo cadastrarEmprestimo(int leitorId, int livroId, LocalDate inicio, LocalDate prevista) {
        if (inicio == null || prevista == null || prevista.isBefore(inicio)) {
            throw new IllegalArgumentException("A devolução prevista deve ser igual ou posterior à retirada.");
        }
        return emprestimos.cadastrarEmprestimo(leitorId, livroId, inicio, prevista);
    }

    public void registrarDevolucao(int emprestimoId, LocalDate data) {
        Emprestimo emprestimo = emprestimos.buscarEmprestimo(emprestimoId);
        emprestimo.devolverEm(data);
        if (data.isAfter(LocalDate.now(clock))) throw new IllegalArgumentException("A data de devolução não pode estar no futuro.");
        emprestimos.registrarDevolucao(emprestimoId, data);
    }

    public Livro buscarLivro(int id) { return livros.buscarLivro(id); }
    public Leitor buscarLeitor(int id) { return leitores.buscarLeitor(id); }
    public Emprestimo buscarEmprestimo(int id) { return emprestimos.buscarEmprestimo(id); }
    public List<Livro> listarLivros() { return livros.listarLivros(); }
    public List<Livro> listarLivrosDisponiveis() { return livros.listarLivrosDisponiveis(); }
    public List<Leitor> listarLeitores() { return leitores.listarLeitores(); }
    public List<Emprestimo> listarEmprestimos() { return emprestimos.listarEmprestimos(); }

    public List<Emprestimo> listarAtivos() {
        return listarEmprestimos().stream().filter(Emprestimo::ativo).toList();
    }

    public List<Emprestimo> listarEmAndamento() {
        LocalDate hoje = LocalDate.now(clock);
        return listarAtivos().stream().filter(e -> !e.dataEmprestimo().isAfter(hoje)).toList();
    }

    public boolean estaReservado(int livroId) {
        LocalDate hoje = LocalDate.now(clock);
        return listarAtivos().stream().anyMatch(e -> e.livro().id() == livroId && e.dataEmprestimo().isAfter(hoje));
    }

    public int contarAtivosDoLeitor(int leitorId) {
        return (int) listarEmAndamento().stream().filter(e -> e.leitor().id() == leitorId).count();
    }
}
