SET NAMES utf8mb4;

INSERT INTO produto (codigo, nome, preco, estoque) VALUES
    ('1001', 'Café 500 g', 18.90, 20),
    ('1002', 'Leite 1 L', 6.50, 30),
    ('1003', 'Pão de forma', 9.80, 15)
ON DUPLICATE KEY UPDATE codigo = produto.codigo;
