-- Vendas antigas a cartão ficam com os dados não informados.
SET @comando = IF(
    EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = DATABASE() AND table_name = 'venda' AND column_name = 'bandeira_cartao'
    ),
    'SELECT 1',
    'ALTER TABLE venda ADD COLUMN bandeira_cartao VARCHAR(40) NULL'
);
PREPARE migrar_cartao FROM @comando;
EXECUTE migrar_cartao;
DEALLOCATE PREPARE migrar_cartao;

SET @comando = IF(
    EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = DATABASE() AND table_name = 'venda' AND column_name = 'cartao_beneficio'
    ),
    'SELECT 1',
    'ALTER TABLE venda ADD COLUMN cartao_beneficio BOOLEAN NULL'
);
PREPARE migrar_cartao FROM @comando;
EXECUTE migrar_cartao;
DEALLOCATE PREPARE migrar_cartao;
