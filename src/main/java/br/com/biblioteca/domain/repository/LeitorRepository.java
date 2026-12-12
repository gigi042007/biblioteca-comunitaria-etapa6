package br.com.biblioteca.domain.repository;

import br.com.biblioteca.domain.model.Leitor;
import java.util.List;

public interface LeitorRepository {
    List<Leitor> listarLeitores();
    Leitor buscarLeitor(int id);
    Leitor cadastrarLeitor(Leitor leitor);
    void atualizarLeitor(Leitor leitor);
}
