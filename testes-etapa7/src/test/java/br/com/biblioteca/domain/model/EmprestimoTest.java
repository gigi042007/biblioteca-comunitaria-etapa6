package br.com.biblioteca.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmprestimoTest {
    private final LocalDate retirada = LocalDate.of(2026, 12, 1);
    private final Livro livro = new Livro(1, "Dom Casmurro", "Machado de Assis", "", false);
    private final Leitor leitor = new Leitor(1, "Ana Silva", "ana@example.com", "");

    @Test
    @DisplayName("Empréstimo sem devolução fica ativo")
    void emprestimoNovoFicaAtivo() {
        Emprestimo emprestimo = criarEmprestimo(null);

        assertTrue(emprestimo.ativo());
    }

    @Test
    @DisplayName("Devolução encerra empréstimo e libera o livro")
    void devolucaoEncerraEmprestimoELiberaLivro() {
        Emprestimo original = criarEmprestimo(null);
        LocalDate devolucao = retirada.plusDays(3);

        Emprestimo devolvido = original.devolverEm(devolucao);

        assertFalse(devolvido.ativo());
        assertEquals(devolucao, devolvido.dataDevolucao());
        assertTrue(devolvido.livro().disponivel());
        assertTrue(original.ativo(), "A instância original deve continuar inalterada.");
        assertFalse(original.livro().disponivel());
    }

    @Test
    @DisplayName("Devolução anterior à retirada é rejeitada")
    void devolucaoAntesDaRetiradaEhRejeitada() {
        Emprestimo emprestimo = criarEmprestimo(null);

        assertThrows(IllegalArgumentException.class,
                () -> emprestimo.devolverEm(retirada.minusDays(1)));
    }

    @Test
    @DisplayName("Data prevista anterior à retirada é rejeitada")
    void previsaoAntesDaRetiradaEhRejeitada() {
        assertThrows(IllegalArgumentException.class,
                () -> new Emprestimo(1, livro, leitor, retirada, retirada.minusDays(1), null));
    }

    private Emprestimo criarEmprestimo(LocalDate devolucao) {
        return new Emprestimo(1, livro, leitor, retirada, retirada.plusDays(7), devolucao);
    }
}
