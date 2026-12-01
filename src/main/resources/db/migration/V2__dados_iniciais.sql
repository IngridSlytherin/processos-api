-- V2: dados de exemplo para a API já subir com processos cadastrados.
-- Os ids não são informados: o banco gera sozinho (IDENTITY).

INSERT INTO processo (numero, classe, assunto, status, data_distribuicao) VALUES
    ('0000001-11.2025.8.26.0100', 'Cível',    'Cobrança',                  'ATIVO',     DATE '2025-05-12'),
    ('0000002-22.2025.8.26.0100', 'Criminal', 'Furto',                     'ATIVO',     DATE '2025-08-03'),
    ('0000003-33.2024.8.26.0100', 'Família',  'Alimentos',                 'ARQUIVADO', DATE '2024-11-20');

-- Movimentações buscando o id pelo número do processo (subconsulta)
INSERT INTO movimentacao (processo_id, descricao, data_hora)
SELECT id, 'Processo distribuído', TIMESTAMP '2025-05-12 10:00:00' FROM processo WHERE numero = '0000001-11.2025.8.26.0100';

INSERT INTO movimentacao (processo_id, descricao, data_hora)
SELECT id, 'Petição inicial juntada', TIMESTAMP '2025-05-15 14:30:00' FROM processo WHERE numero = '0000001-11.2025.8.26.0100';

INSERT INTO movimentacao (processo_id, descricao, data_hora)
SELECT id, 'Processo distribuído', TIMESTAMP '2025-08-03 09:15:00' FROM processo WHERE numero = '0000002-22.2025.8.26.0100';

INSERT INTO movimentacao (processo_id, descricao, data_hora)
SELECT id, 'Processo distribuído', TIMESTAMP '2024-11-20 11:00:00' FROM processo WHERE numero = '0000003-33.2024.8.26.0100';

INSERT INTO movimentacao (processo_id, descricao, data_hora)
SELECT id, 'Processo arquivado', TIMESTAMP '2025-02-10 16:45:00' FROM processo WHERE numero = '0000003-33.2024.8.26.0100';
