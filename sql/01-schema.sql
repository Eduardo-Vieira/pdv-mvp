CREATE TABLE IF NOT EXISTS produto (
    codigo VARCHAR(32) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(18,2) NOT NULL CHECK (preco > 0),
    estoque INT NOT NULL CHECK (estoque >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    total DECIMAL(30,2) NOT NULL,
    recebido DECIMAL(30,2) NOT NULL,
    troco DECIMAL(30,2) NOT NULL,
    forma_pagamento ENUM('DINHEIRO', 'CARTAO', 'PIX') NOT NULL DEFAULT 'DINHEIRO',
    bandeira_cartao VARCHAR(40) NULL,
    cartao_beneficio BOOLEAN NULL,
    criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item_venda (
    venda_id BIGINT NOT NULL,
    numero INT NOT NULL,
    produto_codigo VARCHAR(32) NOT NULL,
    nome_produto VARCHAR(100) NOT NULL,
    quantidade INT NOT NULL CHECK (quantidade > 0),
    preco_unitario DECIMAL(18,2) NOT NULL,
    PRIMARY KEY (venda_id, numero),
    FOREIGN KEY (venda_id) REFERENCES venda(id),
    FOREIGN KEY (produto_codigo) REFERENCES produto(codigo)
) ENGINE=InnoDB;
