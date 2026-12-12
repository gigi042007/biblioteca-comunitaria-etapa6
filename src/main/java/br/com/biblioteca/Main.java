package br.com.biblioteca;

import br.com.biblioteca.application.BibliotecaService;
import br.com.biblioteca.domain.model.Emprestimo;
import br.com.biblioteca.domain.model.Leitor;
import br.com.biblioteca.domain.model.Livro;
import br.com.biblioteca.domain.repository.EmprestimoRepository;
import br.com.biblioteca.domain.repository.LeitorRepository;
import br.com.biblioteca.domain.repository.LivroRepository;
import br.com.biblioteca.infrastructure.config.DriverManagerConnectionFactory;
import br.com.biblioteca.infrastructure.persistence.jdbc.JdbcBibliotecaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Ponto de entrada e autotestes simples para demonstrar as regras sem precisar do MySQL. */
public class Main {
    public static void main(String[] args) {
        executarAutotestes();
        System.out.println("Autotestes de regras de negócio: OK");

        if (args.length > 0 && "--mysql".equals(args[0])) {
            var repository = new JdbcBibliotecaRepository(DriverManagerConnectionFactory.fromClasspath());
            System.out.println("Conexão MySQL: OK");
            System.out.println("Livros cadastrados: " + repository.listarLivros().size());
        } else {
            System.out.println("Para verificar o banco configurado, execute com o argumento --mysql.");
        }
    }

    private static void executarAutotestes() {
        LocalDate hoje = LocalDate.now();
        RepositorioEmMemoria repo = new RepositorioEmMemoria();
        BibliotecaService servico = new BibliotecaService(repo, repo, repo);

        Livro livro = servico.cadastrarLivro("  Dom Casmurro ", "Machado de Assis", "");
        Leitor leitor = servico.cadastrarLeitor("Giovana", "", "");
        exigir("Dom Casmurro".equals(livro.titulo()), "O título deve ser normalizado.");

        Emprestimo emprestimo = servico.cadastrarEmprestimo(leitor.id(), livro.id(), hoje, hoje.plusDays(7));
        exigir(emprestimo.ativo(), "O empréstimo novo deve estar ativo.");
        exigir(servico.listarEmAndamento().size() == 1, "O empréstimo de hoje deve estar em andamento.");
        esperarFalha(() -> servico.cadastrarEmprestimo(leitor.id(), livro.id(), hoje, hoje.plusDays(1)));
        esperarFalha(() -> servico.cadastrarLivro(" ", "Autor", ""));

        servico.registrarDevolucao(emprestimo.id(), hoje);
        exigir(!servico.buscarEmprestimo(emprestimo.id()).ativo(), "A devolução deve encerrar o empréstimo.");
        exigir(servico.buscarLivro(livro.id()).disponivel(), "A devolução deve liberar o livro.");
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }

    private static void esperarFalha(Runnable acao) {
        try {
            acao.run();
            throw new AssertionError("Era esperada uma validação de negócio.");
        } catch (IllegalArgumentException esperado) {
            // O caso de teste passou: a regra rejeitou a entrada inválida.
        }
    }

    /** Repositório em memória usado somente pelo autoteste do ponto de entrada. */
    private static final class RepositorioEmMemoria implements LivroRepository, LeitorRepository, EmprestimoRepository {
        private final List<Livro> livros = new ArrayList<>();
        private final List<Leitor> leitores = new ArrayList<>();
        private final List<Emprestimo> emprestimos = new ArrayList<>();
        private int proximoLivro = 1;
        private int proximoLeitor = 1;
        private int proximoEmprestimo = 1;

        @Override public List<Livro> listarLivros() { return List.copyOf(livros); }
        @Override public List<Livro> listarLivrosDisponiveis() { return livros.stream().filter(Livro::disponivel).toList(); }
        @Override public Livro buscarLivro(int id) { return livros.stream().filter(x -> x.id() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Livro não encontrado.")); }
        @Override public Livro cadastrarLivro(Livro x) { Livro salvo = new Livro(proximoLivro++, x.titulo(), x.autor(), x.isbn(), true); livros.add(salvo); return salvo; }
        @Override public void atualizarLivro(Livro x) { substituirLivro(x); }
        @Override public List<Leitor> listarLeitores() { return List.copyOf(leitores); }
        @Override public Leitor buscarLeitor(int id) { return leitores.stream().filter(x -> x.id() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Leitor não encontrado.")); }
        @Override public Leitor cadastrarLeitor(Leitor x) { Leitor salvo = new Leitor(proximoLeitor++, x.nome(), x.email(), x.telefone()); leitores.add(salvo); return salvo; }
        @Override public void atualizarLeitor(Leitor x) { leitores.removeIf(y -> y.id() == x.id()); leitores.add(x); }
        @Override public List<Emprestimo> listarEmprestimos() { return List.copyOf(emprestimos); }
        @Override public Emprestimo buscarEmprestimo(int id) { return emprestimos.stream().filter(x -> x.id() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado.")); }

        @Override public Emprestimo cadastrarEmprestimo(int leitorId, int livroId, LocalDate inicio, LocalDate prevista) {
            Livro livro = buscarLivro(livroId);
            Leitor leitor = buscarLeitor(leitorId);
            if (!livro.disponivel()) throw new IllegalArgumentException("Esse livro já está emprestado ou reservado.");
            substituirLivro(livro.comDisponibilidade(false));
            Emprestimo x = new Emprestimo(proximoEmprestimo++, livro.comDisponibilidade(false), leitor, inicio, prevista, null);
            emprestimos.add(x);
            return x;
        }

        @Override public void registrarDevolucao(int id, LocalDate data) {
            Emprestimo original = buscarEmprestimo(id);
            Emprestimo devolvido = original.devolverEm(data);
            emprestimos.removeIf(x -> x.id() == id);
            emprestimos.add(devolvido);
            substituirLivro(buscarLivro(original.livro().id()).comDisponibilidade(true));
        }

        private void substituirLivro(Livro livro) {
            livros.removeIf(x -> x.id() == livro.id());
            livros.add(livro);
            livros.sort(Comparator.comparingInt(Livro::id));
        }
    }
}
