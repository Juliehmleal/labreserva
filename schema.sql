DROP DATABASE IF EXISTS labreserva;
CREATE DATABASE labreserva CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE labreserva;

CREATE TABLE usuarios (
                          id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                          nome        VARCHAR(100) NOT NULL,
                          email       VARCHAR(150) NOT NULL UNIQUE,
                          senha_hash  VARCHAR(255) NOT NULL,
                          perfil      ENUM('ALUNO','PROFESSOR','ADMIN') NOT NULL
);

CREATE TABLE laboratorios (
                              id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                              codigo      VARCHAR(20)  NOT NULL UNIQUE,
                              nome        VARCHAR(100) NOT NULL,
                              capacidade  INT          NOT NULL CHECK (capacidade > 0),
                              recursos    VARCHAR(255),
                              ativo       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE reservas (
                          id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
                          laboratorio_id     BIGINT   NOT NULL,
                          usuario_id         BIGINT   NOT NULL,
                          data               DATE     NOT NULL,
                          hora_inicio        TIME     NOT NULL,
                          hora_fim           TIME     NOT NULL,
                          participantes      INT      NOT NULL CHECK (participantes > 0),
                          finalidade         VARCHAR(200) NOT NULL,
                          status             ENUM('PENDENTE','CONFIRMADA','RECUSADA','CANCELADA') NOT NULL,
                          criada_em          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          grupo_recorrencia  VARCHAR(36) NULL,
                          CONSTRAINT fk_reserva_lab     FOREIGN KEY (laboratorio_id) REFERENCES laboratorios(id),
                          CONSTRAINT fk_reserva_usuario FOREIGN KEY (usuario_id)     REFERENCES usuarios(id),
                          INDEX idx_reserva_agenda (laboratorio_id, data, hora_inicio)
);

-- =====================================================================
-- Dados de teste (J01)
-- Todos os usuários de teste usam a senha "senha123" (só para desenvolvimento).
-- O hash é PBKDF2WithHmacSHA256 no formato salt:hash (Base64), gerado pela classe SenhaHasher.
-- As datas são relativas ao dia em que o script roda, para que sempre existam reservas
-- passadas e futuras. @seg é a próxima segunda-feira.
-- =====================================================================
SET @senha_hash = 'W/QQCGPfbxQ78li76pvsDA==:ng79V/DxPqzO5+W3ntVu7eSdiHm2FUuPPe3ja6/ACSA=';
SET @seg = DATE_ADD(CURDATE(), INTERVAL (7 - WEEKDAY(CURDATE())) DAY);

INSERT INTO usuarios (nome, email, senha_hash, perfil) VALUES
('Administrador',     'admin@ifsp.edu.br',       @senha_hash, 'ADMIN'),
('Prof. Carlos Lima', 'carlos@ifsp.edu.br',      @senha_hash, 'PROFESSOR'),
('Profa. Ana Souza',  'ana@ifsp.edu.br',         @senha_hash, 'PROFESSOR'),
('Aluno Pedro',       'pedro@aluno.ifsp.edu.br', @senha_hash, 'ALUNO'),
('Aluna Maria',       'maria@aluno.ifsp.edu.br', @senha_hash, 'ALUNO'),
('Aluno João',        'joao@aluno.ifsp.edu.br',  @senha_hash, 'ALUNO');

INSERT INTO laboratorios (codigo, nome, capacidade, recursos, ativo) VALUES
('LAB01', 'Laboratório de Redes',       30, 'Projetor, ar-condicionado, switches', TRUE),
('LAB02', 'Laboratório de Programação', 25, 'Computadores, projetor',              TRUE),
('LAB03', 'Laboratório de Eletrônica',  15, 'Bancadas, osciloscópios',             TRUE),
('LAB04', 'Laboratório de Química',     20, 'Capela de exaustão',                  FALSE);

INSERT INTO reservas (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes, finalidade, status, grupo_recorrencia) VALUES
-- passadas
(1, 4, DATE_SUB(@seg, INTERVAL 14 DAY), '08:00', '10:00', 20, 'Aula prática de cabeamento',    'CONFIRMADA', NULL),
(2, 2, DATE_SUB(@seg, INTERVAL 13 DAY), '14:00', '16:00', 22, 'Oficina de Java',               'CONFIRMADA', NULL),
(3, 5, DATE_SUB(@seg, INTERVAL 13 DAY), '09:00', '10:00',  8, 'Medição com osciloscópio',      'RECUSADA',   NULL),
(1, 6, DATE_SUB(@seg, INTERVAL 14 DAY), '19:00', '20:00',  5, 'Revisão de redes',              'CANCELADA',  NULL),
-- futuras
(2, 3, @seg,                            '10:00', '12:00', 25, 'Aula de banco de dados',        'CONFIRMADA', NULL),
(1, 3, DATE_ADD(@seg, INTERVAL 1 DAY),  '10:00', '12:00', 18, 'Aula de roteamento',            'CONFIRMADA', NULL),
-- pendente que passou a conflitar com a confirmada acima (aprovar deve dar 409)
(1, 4, DATE_ADD(@seg, INTERVAL 1 DAY),  '10:00', '11:00',  2, 'Estudo para prova de redes',    'PENDENTE',   NULL),
(1, 4, DATE_ADD(@seg, INTERVAL 2 DAY),  '08:00', '09:00',  3, 'Grupo de estudos de redes',     'PENDENTE',   NULL),
(1, 5, DATE_ADD(@seg, INTERVAL 3 DAY),  '14:00', '16:00',  4, 'Projeto integrador',            'PENDENTE',   NULL),
(3, 2, DATE_ADD(@seg, INTERVAL 2 DAY),  '14:00', '16:00', 12, 'Aula recorrente de eletrônica', 'CONFIRMADA', 'rec-carlos-0001'),
(3, 2, DATE_ADD(@seg, INTERVAL 9 DAY),  '14:00', '16:00', 12, 'Aula recorrente de eletrônica', 'CONFIRMADA', 'rec-carlos-0001'),
(2, 6, DATE_ADD(@seg, INTERVAL 4 DAY),  '15:00', '17:00',  4, 'Treino para maratona',          'RECUSADA',   NULL),
(2, 5, DATE_ADD(@seg, INTERVAL 3 DAY),  '08:00', '09:00',  3, 'Revisão de algoritmos',         'CANCELADA',  NULL),
(3, 6, DATE_ADD(@seg, INTERVAL 4 DAY),  '09:00', '10:00',  2, 'Montagem de circuito',          'PENDENTE',   NULL);
