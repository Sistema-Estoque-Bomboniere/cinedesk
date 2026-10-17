SET NAMES utf8mb4;
DROP DATABASE IF EXISTS cinedesk;
CREATE DATABASE cinedesk;
USE cinedesk;

CREATE TABLE funcionario
(
    id_funcionario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (login)
);

CREATE TABLE movimentacao_estoque
(
    id_movimentacao INT PRIMARY KEY AUTO_INCREMENT,
    id_produto INT NOT NULL,
    id_funcionario INT NOT NULL,
    quantidade INT NOT NULL,
    tipo_movimentacao ENUM('entrada', 'saida') NOT NULL DEFAULT 'entrada',
    data_hora_movimentacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacao VARCHAR(255) NULL
);

CREATE TABLE produto
(
    id_produto INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NULL,
    id_categoria_produto INT NOT NULL,
    quantidade INT NOT NULL DEFAULT 0,
    preco_unitario DECIMAL(10,2) NOT NULL,
    estoque_minimo INT NOT NULL DEFAULT 10,
    preco_compra DECIMAL(10,2) NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE categoria_produto
(
    id_categoria_produto INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL,
    UNIQUE (nome)
);

CREATE TABLE cliente
(
    id_cliente INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL,
    email VARCHAR(120) NOT NULL,
    telefone CHAR(15) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (cpf),
    UNIQUE (email)
);

ALTER TABLE movimentacao_estoque ADD FOREIGN KEY (id_produto) REFERENCES produto (id_produto);
ALTER TABLE movimentacao_estoque ADD FOREIGN KEY (id_funcionario) REFERENCES funcionario (id_funcionario);
ALTER TABLE produto ADD FOREIGN KEY (id_categoria_produto) REFERENCES categoria_produto (id_categoria_produto);

-- Categorias fixas do sistema. Não são dados de teste: produtos exigem categoria.
INSERT INTO categoria_produto (nome) VALUES ('Alimento'), ('Bebida'), ('Doce');
