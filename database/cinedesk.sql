SET NAMES utf8mb4;
CREATE DATABASE cinedesk
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE cinedesk;


CREATE TABLE funcionario (
    id_funcionario INT PRIMARY KEY AUTO_INCREMENT,
    nome           VARCHAR(100) NOT NULL,
    login          VARCHAR(50)  NOT NULL,
    senha          VARCHAR(255) NOT NULL,
    perfil         ENUM('ADMINISTRADOR', 'OPERADOR') NOT NULL DEFAULT 'OPERADOR',
    ativo          BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (login)
);

CREATE TABLE categoria_produto (
    id_categoria_produto INT PRIMARY KEY AUTO_INCREMENT,
    nome                 VARCHAR(50) NOT NULL,
    UNIQUE (nome)
);

CREATE TABLE produto (
    id_produto           INT PRIMARY KEY AUTO_INCREMENT,
    nome                 VARCHAR(100)  NOT NULL,
    descricao            VARCHAR(255)  NULL,
    id_categoria_produto INT           NOT NULL,
    quantidade           INT           NOT NULL DEFAULT 0,
    preco_unitario       DECIMAL(10,2) NOT NULL,
    estoque_minimo       INT           NOT NULL DEFAULT 10,
    preco_compra         DECIMAL(10,2) NULL,
    ativo                BOOLEAN       NOT NULL DEFAULT TRUE,
    CHECK (quantidade >= 0),
    CHECK (preco_unitario >= 0),
    CHECK (estoque_minimo >= 0)
);

CREATE TABLE cliente (
    id_cliente INT PRIMARY KEY AUTO_INCREMENT,
    nome       VARCHAR(100) NOT NULL,
    cpf        CHAR(11)     NOT NULL,
    email      VARCHAR(120) NOT NULL,
    telefone   VARCHAR(11)  NOT NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (cpf),
    UNIQUE (email)
);

CREATE TABLE movimentacao_estoque (
    id_movimentacao         INT PRIMARY KEY AUTO_INCREMENT,
    id_produto              INT NOT NULL,
    id_funcionario          INT NOT NULL,
    quantidade              INT NOT NULL,
    tipo_movimentacao       ENUM('ENTRADA', 'SAIDA') NOT NULL DEFAULT 'ENTRADA',
    data_hora_movimentacao  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacao              VARCHAR(255) NULL,
    CHECK (quantidade > 0)
);

ALTER TABLE movimentacao_estoque ADD FOREIGN KEY (id_produto) REFERENCES produto (id_produto);
ALTER TABLE movimentacao_estoque ADD FOREIGN KEY (id_funcionario) REFERENCES funcionario (id_funcionario);
ALTER TABLE produto ADD FOREIGN KEY (id_categoria_produto) REFERENCES categoria_produto (id_categoria_produto);

