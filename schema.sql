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