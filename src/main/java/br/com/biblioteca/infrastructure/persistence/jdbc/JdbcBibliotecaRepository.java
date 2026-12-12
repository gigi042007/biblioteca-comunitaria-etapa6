package br.com.biblioteca.infrastructure.persistence.jdbc;

import br.com.biblioteca.domain.model.Emprestimo;
import br.com.biblioteca.domain.model.Leitor;
import br.com.biblioteca.domain.model.Livro;
import br.com.biblioteca.domain.repository.EmprestimoRepository;
import br.com.biblioteca.domain.repository.LeitorRepository;
import br.com.biblioteca.domain.repository.LivroRepository;
import br.com.biblioteca.infrastructure.config.ConnectionFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Implementação MySQL; concentra SQL, mapeamento e transações. */
public final class JdbcBibliotecaRepository implements LivroRepository, LeitorRepository, EmprestimoRepository {
    private final ConnectionFactory connections;

    public JdbcBibliotecaRepository(ConnectionFactory connections) { this.connections = connections; }

    @Override public List<Livro> listarLivros() {
        return consultarLivros("SELECT id,titulo,autor,isbn,disponivel FROM livros ORDER BY titulo");
    }

    @Override public List<Livro> listarLivrosDisponiveis() {
        return consultarLivros("SELECT id,titulo,autor,isbn,disponivel FROM livros WHERE disponivel=TRUE ORDER BY titulo");
    }

    private List<Livro> consultarLivros(String sql) {
        List<Livro> livros = new ArrayList<>();
        try (Connection c = connections.abrir(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) livros.add(mapLivro(r));
            return livros;
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public Livro buscarLivro(int id) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "SELECT id,titulo,autor,isbn,disponivel FROM livros WHERE id=?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) return mapLivro(r);
                throw new IllegalArgumentException("Livro não encontrado.");
            }
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public Livro cadastrarLivro(Livro livro) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "INSERT INTO livros(titulo,autor,isbn,disponivel) VALUES(?,?,?,TRUE)", Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, livro.titulo()); s.setString(2, livro.autor()); s.setString(3, livro.isbn()); s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) { keys.next(); return buscarLivro(keys.getInt(1)); }
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public void atualizarLivro(Livro livro) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "UPDATE livros SET titulo=?,autor=?,isbn=? WHERE id=?")) {
            s.setString(1, livro.titulo()); s.setString(2, livro.autor()); s.setString(3, livro.isbn()); s.setInt(4, livro.id());
            if (s.executeUpdate() == 0) throw new IllegalArgumentException("Livro não encontrado.");
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public List<Leitor> listarLeitores() {
        List<Leitor> leitores = new ArrayList<>();
        try (Connection c = connections.abrir(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT id,nome,email,telefone FROM leitores ORDER BY nome")) {
            while (r.next()) leitores.add(mapLeitor(r));
            return leitores;
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public Leitor buscarLeitor(int id) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "SELECT id,nome,email,telefone FROM leitores WHERE id=?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) return mapLeitor(r);
                throw new IllegalArgumentException("Leitor não encontrado.");
            }
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public Leitor cadastrarLeitor(Leitor leitor) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "INSERT INTO leitores(nome,email,telefone) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, leitor.nome()); s.setString(2, leitor.email()); s.setString(3, leitor.telefone()); s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) { keys.next(); return buscarLeitor(keys.getInt(1)); }
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public void atualizarLeitor(Leitor leitor) {
        try (Connection c = connections.abrir(); PreparedStatement s = c.prepareStatement(
                "UPDATE leitores SET nome=?,email=?,telefone=? WHERE id=?")) {
            s.setString(1, leitor.nome()); s.setString(2, leitor.email()); s.setString(3, leitor.telefone()); s.setInt(4, leitor.id());
            if (s.executeUpdate() == 0) throw new IllegalArgumentException("Leitor não encontrado.");
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public List<Emprestimo> listarEmprestimos() {
        String sql = "SELECT e.id,e.data_emprestimo,e.data_prevista_devolucao,e.data_devolucao,"
                + "l.id livro_id,l.titulo,l.autor,l.isbn,l.disponivel,u.id leitor_id,u.nome,u.email,u.telefone "
                + "FROM emprestimos e JOIN livros l ON l.id=e.livro_id "
                + "JOIN leitores u ON u.id=e.leitor_id ORDER BY e.data_prevista_devolucao,e.id";
        List<Emprestimo> emprestimos = new ArrayList<>();
        try (Connection c = connections.abrir(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) emprestimos.add(mapEmprestimo(r));
            return emprestimos;
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public Emprestimo buscarEmprestimo(int id) {
        return listarEmprestimos().stream().filter(e -> e.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));
    }

    @Override public Emprestimo cadastrarEmprestimo(int leitorId, int livroId, LocalDate inicio, LocalDate prevista) {
        if (inicio == null || prevista == null || prevista.isBefore(inicio)) {
            throw new IllegalArgumentException("A devolução prevista deve ser igual ou posterior à retirada.");
        }
        try (Connection c = connections.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement s = c.prepareStatement("SELECT disponivel FROM livros WHERE id=? FOR UPDATE")) {
                    s.setInt(1, livroId);
                    try (ResultSet r = s.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Livro não encontrado.");
                        if (!r.getBoolean(1)) throw new IllegalArgumentException("Esse livro já está emprestado ou reservado.");
                    }
                }
                try (PreparedStatement s = c.prepareStatement("SELECT id FROM leitores WHERE id=?")) {
                    s.setInt(1, leitorId);
                    try (ResultSet r = s.executeQuery()) { if (!r.next()) throw new IllegalArgumentException("Leitor não encontrado."); }
                }
                int id;
                try (PreparedStatement s = c.prepareStatement(
                        "INSERT INTO emprestimos(livro_id,leitor_id,data_emprestimo,data_prevista_devolucao) VALUES(?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    s.setInt(1, livroId); s.setInt(2, leitorId); s.setDate(3, Date.valueOf(inicio));
                    s.setDate(4, Date.valueOf(prevista)); s.executeUpdate();
                    try (ResultSet keys = s.getGeneratedKeys()) { keys.next(); id = keys.getInt(1); }
                }
                try (PreparedStatement s = c.prepareStatement("UPDATE livros SET disponivel=FALSE WHERE id=?")) {
                    s.setInt(1, livroId); s.executeUpdate();
                }
                c.commit();
                return buscarEmprestimo(id);
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof IllegalArgumentException iae) throw iae;
                if (ex instanceof SQLException sql) throw falha(sql);
                throw new IllegalStateException(ex);
            } finally { c.setAutoCommit(true); }
        } catch (SQLException ex) { throw falha(ex); }
    }

    @Override public void registrarDevolucao(int emprestimoId, LocalDate data) {
        try (Connection c = connections.abrir()) {
            c.setAutoCommit(false);
            try {
                int livroId;
                try (PreparedStatement s = c.prepareStatement(
                        "SELECT livro_id,data_emprestimo,data_devolucao FROM emprestimos WHERE id=? FOR UPDATE")) {
                    s.setInt(1, emprestimoId);
                    try (ResultSet r = s.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Empréstimo não encontrado.");
                        if (r.getDate("data_devolucao") != null) throw new IllegalArgumentException("Este empréstimo já foi devolvido.");
                        livroId = r.getInt("livro_id");
                        LocalDate retirada = r.getDate("data_emprestimo").toLocalDate();
                        if (data == null || data.isBefore(retirada)) throw new IllegalArgumentException("A devolução não pode ser anterior à retirada.");
                    }
                }
                try (PreparedStatement s = c.prepareStatement("UPDATE emprestimos SET data_devolucao=? WHERE id=?")) {
                    s.setDate(1, Date.valueOf(data)); s.setInt(2, emprestimoId); s.executeUpdate();
                }
                try (PreparedStatement s = c.prepareStatement("UPDATE livros SET disponivel=TRUE WHERE id=?")) {
                    s.setInt(1, livroId); s.executeUpdate();
                }
                c.commit();
            } catch (IllegalArgumentException ex) {
                c.rollback(); throw ex;
            } catch (SQLException ex) {
                c.rollback(); throw falha(ex);
            } finally { c.setAutoCommit(true); }
        } catch (SQLException ex) { throw falha(ex); }
    }

    private static Livro mapLivro(ResultSet r) throws SQLException {
        return new Livro(r.getInt("id"), r.getString("titulo"), r.getString("autor"), r.getString("isbn"), r.getBoolean("disponivel"));
    }

    private static Leitor mapLeitor(ResultSet r) throws SQLException {
        return new Leitor(r.getInt("id"), r.getString("nome"), r.getString("email"), r.getString("telefone"));
    }

    private static Emprestimo mapEmprestimo(ResultSet r) throws SQLException {
        Livro livro = new Livro(r.getInt("livro_id"), r.getString("titulo"), r.getString("autor"), r.getString("isbn"), r.getBoolean("disponivel"));
        Leitor leitor = new Leitor(r.getInt("leitor_id"), r.getString("nome"), r.getString("email"), r.getString("telefone"));
        Date devolucao = r.getDate("data_devolucao");
        return new Emprestimo(r.getInt("id"), livro, leitor, r.getDate("data_emprestimo").toLocalDate(),
                r.getDate("data_prevista_devolucao").toLocalDate(), devolucao == null ? null : devolucao.toLocalDate());
    }

    private static DataAccessException falha(SQLException ex) {
        return new DataAccessException("Falha ao acessar o MySQL: " + ex.getMessage(), ex);
    }
}
