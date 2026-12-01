INSERT INTO books (id, title) VALUES (1, 'Desbravando Orientação a Objetos e SOLID');

INSERT INTO book_chapters (id, book_id, chapter_order, title, markdown_content) VALUES
(1, 1, 1, 'Para que serve OO?', '# Para que serve OO?

## Modelagem e Dependências

Você aprendeu Orientação a Objetos para modelar domínios ricos e gerenciar dependências com polimorfismo.'),
(2, 1, 2, 'S.O.L.I.D.', '# S.O.L.I.D.

## Os princípios fundamentais

Robert C. Martin consolidou os cinco princípios que guiam sistemas coesos, desacoplados e abertos à evolução.'),
(3, 1, 3, 'Referências', '# Referências

MARTIN, Robert Cecil. _The Principles of OOD_. 2005.
AQUILES, Alexandre. _Desbravando SOLID_. Casa do Código.');

ALTER TABLE books ALTER COLUMN id RESTART WITH 10;
ALTER TABLE book_chapters ALTER COLUMN id RESTART WITH 10;
