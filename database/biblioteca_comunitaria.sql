-- Execute uma vez no MySQL Workbench para criar o banco e os dados iniciais.
CREATE DATABASE IF NOT EXISTS biblioteca_comunitaria
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca_comunitaria;

CREATE TABLE IF NOT EXISTS livros (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  titulo VARCHAR(180) NOT NULL,
  autor VARCHAR(140) NOT NULL,
  isbn VARCHAR(30) NOT NULL DEFAULT '',
  disponivel BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS leitores (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(140) NOT NULL,
  email VARCHAR(180) NOT NULL DEFAULT '',
  telefone VARCHAR(40) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS emprestimos (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  livro_id INT NOT NULL,
  leitor_id INT NOT NULL,
  data_emprestimo DATE NOT NULL,
  data_prevista_devolucao DATE NOT NULL,
  data_devolucao DATE NULL,
  chave_inicial VARCHAR(40) NULL UNIQUE,
  CONSTRAINT fk_emprestimo_livro FOREIGN KEY (livro_id) REFERENCES livros(id),
  CONSTRAINT fk_emprestimo_leitor FOREIGN KEY (leitor_id) REFERENCES leitores(id),
  CONSTRAINT chk_periodo_emprestimo CHECK (data_prevista_devolucao >= data_emprestimo)
) ENGINE=InnoDB;

-- Os dados iniciais usam NOT EXISTS/uma chave única para evitar duplicação ao reexecutar o script.
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'O Pequeno Príncipe','Antoine de Saint-Exupéry','978-85-7406-472-8',FALSE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='O Pequeno Príncipe');
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'Capitães da Areia','Jorge Amado','978-85-359-0277-8',FALSE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='Capitães da Areia');
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'Quarto de Despejo','Carolina Maria de Jesus','978-85-01-00007-1',TRUE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='Quarto de Despejo');
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'A Hora da Estrela','Clarice Lispector','978-85-209-2328-2',FALSE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='A Hora da Estrela');
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'Dom Casmurro','Machado de Assis','978-85-7232-144-2',FALSE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='Dom Casmurro');
INSERT INTO livros(titulo,autor,isbn,disponivel)
SELECT 'Vidas Secas','Graciliano Ramos','978-85-359-0278-5',TRUE
WHERE NOT EXISTS (SELECT 1 FROM livros WHERE titulo='Vidas Secas');

INSERT INTO leitores(nome,email,telefone)
SELECT 'Ana Souza','ana.souza@exemplo.com','(11) 98888-0101' WHERE NOT EXISTS (SELECT 1 FROM leitores WHERE nome='Ana Souza');
INSERT INTO leitores(nome,email,telefone)
SELECT 'Marcos Lima','marcos.lima@exemplo.com','(11) 97777-0202' WHERE NOT EXISTS (SELECT 1 FROM leitores WHERE nome='Marcos Lima');
INSERT INTO leitores(nome,email,telefone)
SELECT 'Joana Alves','joana.alves@exemplo.com','(11) 96666-0303' WHERE NOT EXISTS (SELECT 1 FROM leitores WHERE nome='Joana Alves');
INSERT INTO leitores(nome,email,telefone)
SELECT 'Pedro Santos','pedro.santos@exemplo.com','(11) 95555-0404' WHERE NOT EXISTS (SELECT 1 FROM leitores WHERE nome='Pedro Santos');
INSERT INTO leitores(nome,email,telefone)
SELECT 'Lia Ferreira','lia.ferreira@exemplo.com','(11) 94444-0505' WHERE NOT EXISTS (SELECT 1 FROM leitores WHERE nome='Lia Ferreira');

INSERT INTO emprestimos(livro_id,leitor_id,data_emprestimo,data_prevista_devolucao,chave_inicial)
SELECT l.id,u.id,CURRENT_DATE - INTERVAL 7 DAY,CURRENT_DATE,'seed-pequeno-principe'
FROM livros l JOIN leitores u ON u.nome='Marcos Lima' WHERE l.titulo='O Pequeno Príncipe'
AND NOT EXISTS(SELECT 1 FROM emprestimos WHERE chave_inicial='seed-pequeno-principe');
INSERT INTO emprestimos(livro_id,leitor_id,data_emprestimo,data_prevista_devolucao,chave_inicial)
SELECT l.id,u.id,CURRENT_DATE - INTERVAL 14 DAY,CURRENT_DATE - INTERVAL 2 DAY,'seed-capitaes'
FROM livros l JOIN leitores u ON u.nome='Ana Souza' WHERE l.titulo='Capitães da Areia'
AND NOT EXISTS(SELECT 1 FROM emprestimos WHERE chave_inicial='seed-capitaes');
INSERT INTO emprestimos(livro_id,leitor_id,data_emprestimo,data_prevista_devolucao,chave_inicial)
SELECT l.id,u.id,CURRENT_DATE - INTERVAL 9 DAY,CURRENT_DATE + INTERVAL 5 DAY,'seed-hora-estrela'
FROM livros l JOIN leitores u ON u.nome='Lia Ferreira' WHERE l.titulo='A Hora da Estrela'
AND NOT EXISTS(SELECT 1 FROM emprestimos WHERE chave_inicial='seed-hora-estrela');
INSERT INTO emprestimos(livro_id,leitor_id,data_emprestimo,data_prevista_devolucao,chave_inicial)
SELECT l.id,u.id,CURRENT_DATE - INTERVAL 7 DAY,CURRENT_DATE + INTERVAL 7 DAY,'seed-dom-casmurro'
FROM livros l JOIN leitores u ON u.nome='Joana Alves' WHERE l.titulo='Dom Casmurro'
AND NOT EXISTS(SELECT 1 FROM emprestimos WHERE chave_inicial='seed-dom-casmurro');
