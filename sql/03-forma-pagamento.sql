-- As vendas anteriores foram recebidas em dinheiro.
SET @comando = IF(
    EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = DATABASE() AND table_name = 'venda' AND column_name = 'forma_pagamento'
    ),
    'SELECT 1',
    'ALTER TABLE venda ADD COLUMN forma_pagamento ENUM(''DINHEIRO'', ''CARTAO'', ''PIX'') NOT NULL DEFAULT ''DINHEIRO'''
);

PREPARE migrar_pagamento FROM @comando;
EXECUTE migrar_pagamento;
DEALLOCATE PREPARE migrar_pagamento;
