-- Catálogo de referência com 50 produtos e EAN-13 verificado.
-- Preços unitários em reais consultados em 07/12/2026.
-- Ajuste os preços e dê entrada no estoque conforme a realidade da loja.
-- Produtos já cadastrados conservam descrição, preço e estoque.
SET NAMES utf8mb4;

INSERT INTO produto (codigo, nome, preco, estoque) VALUES
    -- https://www.nsasupermercados.com.br/produto/165624/achocolatado-em-po-toddy-750-gramas
    ('7892840819170', 'ACHOCOLATADO EM PÓ TODDY 750 GRAMAS', 21.90, 0),
    -- https://www.nsasupermercados.com.br/produto/409393/arroz-colibri-premium-1kg
    ('7898320460382', 'ARROZ COLIBRI PREMIUM 1KG', 5.99, 0),
    -- https://www.nsasupermercados.com.br/produto/4770/arroz-prato-fino-agulhinha-1-kg
    ('7896290300189', 'ARROZ PRATO FINO AGULHINHA 1 KG', 8.99, 0),
    -- https://www.nsasupermercados.com.br/produto/85415/arroz-solito-integral-1kg
    ('7896062601063', 'ARROZ SOLITO INTEGRAL 1KG', 4.89, 0),
    -- https://www.nsasupermercados.com.br/produto/4803/arroz-solito-tipo-1-5kg
    ('7896062699961', 'ARROZ SOLITO TIPO 1 5KG', 24.90, 0),
    -- https://www.nsasupermercados.com.br/produto/85445/atum-solido-em-oleo-robinson-crusoe-170-gramas
    ('7898943163035', 'ATUM SÓLIDO EM ÓLEO ROBINSON CRUSOE 170 GRAMAS', 12.99, 0),
    -- https://www.nsasupermercados.com.br/produto/5329/azeite-andorinha-extra-virgem-portugues-500-ml
    ('5601216120152', 'AZEITE ANDORINHA EXTRA VIRGEM PORTUGUÊS 500 ML', 36.90, 0),
    -- https://www.nsasupermercados.com.br/produto/5427/azeite-gallo-extra-virgem-portugues-500-ml
    ('5601252231164', 'AZEITE GALLO EXTRA VIRGEM PORTUGUÊS 500 ML', 38.90, 0),
    -- https://www.nsasupermercados.com.br/produto/92949/acucar-refinado-alto-alegre-1kg
    ('7896508200034', 'AÇÚCAR REFINADO ALTO ALEGRE 1KG', 4.99, 0),
    -- https://www.nsasupermercados.com.br/produto/907/acucar-refinado-uniao-1kg
    ('7891910000197', 'AÇÚCAR REFINADO UNIÃO 1KG', 4.79, 0),
    -- https://www.nsasupermercados.com.br/produto/10506/biscoito-galo-rosquinha-coco-400g
    ('7896022204525', 'BISCOITO GALO ROSQUINHA COCO 400G', 5.29, 0),
    -- https://www.nsasupermercados.com.br/produto/262242/biscoito-nestle-chocobiscuits-ao-leite-80g
    ('7891000402979', 'BISCOITO NESTLE CHOCOBISCUITS AO LEITE 80G', 7.99, 0),
    -- https://www.nsasupermercados.com.br/produto/10329/biscoito-recheado-chocolicia-chocolate-143g
    ('7622300747442', 'BISCOITO RECHEADO CHOCOLICIA CHOCOLATE 143G', 6.49, 0),
    -- https://www.nsasupermercados.com.br/produto/413757/cafe-jb-500g
    ('7898054270011', 'CAFE JB 500G', 29.98, 0),
    -- https://www.nsasupermercados.com.br/produto/13613/cafe-3-coracoes-tradicional-500-gramas
    ('7896005800010', 'CAFÉ 3 CORAÇÕES TRADICIONAL 500 GRAMAS', 27.90, 0),
    -- https://www.nsasupermercados.com.br/produto/33747/creme-de-leite-frimesa-200g
    ('7896275960575', 'CREME DE LEITE FRIMESA 200G', 4.69, 0),
    -- https://www.nsasupermercados.com.br/produto/79926/detergente-limpol-coco-500ml
    ('7891022640007', 'DETERGENTE LIMPOL COCO 500ML', 2.99, 0),
    -- https://www.nsasupermercados.com.br/produto/79924/detergente-limpol-neutro-500ml
    ('7891022638004', 'DETERGENTE LIMPOL NEUTRO 500ML', 2.99, 0),
    -- https://www.nsasupermercados.com.br/produto/36955/extrato-de-tomate-quero-130g
    ('7896102502183', 'EXTRATO DE TOMATE QUERO 130G', 2.49, 0),
    -- https://www.nsasupermercados.com.br/produto/37593/farinha-de-trigo-nita-1kg
    ('7898234850019', 'FARINHA DE TRIGO NITA 1KG', 5.19, 0),
    -- https://www.nsasupermercados.com.br/produto/139194/farofa-mineira-tradicional-350-gr
    ('7898933433018', 'FAROFA DE MANDIOCA TEMPERADA MINEIRA TRADICIONAL 350 GR', 7.49, 0),
    -- https://www.nsasupermercados.com.br/produto/363211/feijao-carioca-colibri-1kg
    ('7898320460016', 'FEIJAO CARIOCA COLIBRI 1KG', 9.98, 0),
    -- https://www.nsasupermercados.com.br/produto/410753/feijao-colibri-500grs-branco
    ('7898320460313', 'FEIJAO COLIBRI 500GRS BRANCO', 7.99, 0),
    -- https://www.nsasupermercados.com.br/produto/91561/feijao-pedretti-preto-1-kg
    ('7896558310073', 'FEIJÃO PEDRETTI PRETO 1 KG', 9.29, 0),
    -- https://www.nsasupermercados.com.br/produto/40075/fuba-pre-cozido-yoki-500-gramas
    ('7891095200184', 'FUBÁ PRÉ-COZIDO YOKI 500 GRAMAS', 4.39, 0),
    -- https://www.nsasupermercados.com.br/produto/33746/leite-condensado-frimesa-395g
    ('7896275960896', 'LEITE CONDENSADO FRIMESA 395G', 8.49, 0),
    -- https://www.nsasupermercados.com.br/produto/47428/leite-condensado-italac-semidesnatado-395-gramas
    ('7898080640413', 'LEITE CONDENSADO ITALAC SEMIDESNATADO 395 GRAMAS', 6.99, 0),
    -- https://www.nsasupermercados.com.br/produto/48048/leite-em-po-integral-piracanjuba-400g
    ('7898215152347', 'LEITE EM PÓ INTEGRAL PIRACANJUBA 400G', 18.90, 0),
    -- https://www.nsasupermercados.com.br/produto/95449/leite-ninho-integral-1l
    ('7898215157403', 'LEITE NINHO INTEGRAL 1L', 7.29, 0),
    -- https://nobrehortifruti.com.br/produto/leite-uht-batavo-desnatado-1l
    ('7891097018190', 'Leite UHT desnatado Batavo 1 L', 6.50, 0),
    -- https://www.nsasupermercados.com.br/produto/47846/leite-uht-integral-italac-1l
    ('7898080640611', 'LEITE UHT INTEGRAL ITALAC 1L', 6.19, 0),
    -- https://www.nsasupermercados.com.br/produto/118631/macarrao-espaguete-dona-benta-semola-no8-500-gramas
    ('7896005286524', 'MACARRÃO ESPAGUETE DONA BENTA SEMOLA Nº8 500 GRAMAS', 3.99, 0),
    -- https://www.nsasupermercados.com.br/produto/50915/macarrao-espaguete-renata-grano-duro-numero-8-superiore-500g
    ('7896022200046', 'MACARRÃO ESPAGUETE RENATA GRANO DURO NÚMERO 8 SUPERIORE 500G', 10.29, 0),
    -- https://www.nsasupermercados.com.br/produto/50673/macarrao-galo-semolado-espaguete-8-500g
    ('7896022200879', 'MACARRÃO GALO SEMOLADO ESPAGUETE 8 500G', 4.59, 0),
    -- https://www.nsasupermercados.com.br/produto/364614/macarrao-liane-espaguete-400g
    ('7896080820705', 'MACARRÃO LIANE ESPAGUETE 400G', 2.79, 0),
    -- https://www.nsasupermercados.com.br/produto/50922/macarrao-renata-grano-duro-integrale-no-8-espaguetti-500-gramas
    ('7896022201340', 'MACARRÃO RENATA GRANO DURO INTEGRALE Nº 8 ESPAGUETTI 500 GRAMAS', 10.29, 0),
    -- https://www.nsasupermercados.com.br/produto/202349/molho-tomate-pomarola-sache-300gr
    ('7896036099988', 'MOLHO TOMATE POMAROLA SACHE 300GR', 3.89, 0),
    -- https://www.nsasupermercados.com.br/produto/54347/molho-tomate-val-tradicional-340g
    ('7898045701111', 'MOLHO TOMATE VAL TRADICIONAL 340G', 1.59, 0),
    -- https://www.nsasupermercados.com.br/produto/123983/refrigerante-antarctica-guarana-200ml
    ('7891991014908', 'REFRIGERANTE ANTARCTICA GUARANA 200ML', 1.99, 0),
    -- https://www.nsasupermercados.com.br/produto/64817/refrigerante-coca-cola-350ml
    ('7894900010015', 'REFRIGERANTE COCA-COLA 350ML', 4.19, 0),
    -- https://www.nsasupermercados.com.br/produto/87913/refrigerante-coca-cola-sem-acucar-1-litro
    ('7894900701715', 'REFRIGERANTE COCA-COLA SEM AÇÚCAR 1 LITRO', 7.59, 0),
    -- https://www.nsasupermercados.com.br/produto/83172/sabonete-protex-suave-85g
    ('7891024034941', 'SABONETE PROTEX SUAVE 85G', 4.99, 0),
    -- https://www.nsasupermercados.com.br/produto/84900/sabao-em-po-brilhante-limpeza-total-brilho-ativo-800-gramas
    ('7891150066571', 'SABÃO EM PÓ BRILHANTE LIMPEZA TOTAL BRILHO ATIVO 800 GRAMAS', 13.99, 0),
    -- https://www.nsasupermercados.com.br/produto/80853/sabao-em-po-omo-lavagem-perfeita-800g
    ('7891150064324', 'SABÃO EM PÓ OMO LAVAGEM PERFEITA 800G', 14.98, 0),
    -- https://www.nsasupermercados.com.br/produto/88098/sardinha-88-com-oleo-125-gramas
    ('7891167023017', 'SARDINHA 88 COM ÓLEO 125 GRAMAS', 7.59, 0),
    -- https://www.nsasupermercados.com.br/produto/44825/agua-mineral-crystal-sem-gas-15l
    ('7894900530032', 'ÁGUA MINERAL CRYSTAL SEM GÁS 1,5L', 4.19, 0),
    -- https://www.nsasupermercados.com.br/produto/44868/agua-mineral-crystal-sem-gas-500ml
    ('7894900530001', 'ÁGUA MINERAL CRYSTAL SEM GÁS 500ML', 2.59, 0),
    -- https://www.nsasupermercados.com.br/produto/27307/oleo-de-soja-cocamar-900ml
    ('7897001010014', 'ÓLEO DE SOJA COCAMAR 900ML', 8.29, 0),
    -- https://www.nsasupermercados.com.br/produto/55330/oleo-de-soja-liza-900ml
    ('7896036090244', 'ÓLEO DE SOJA LIZA 900ML', 8.79, 0),
    -- https://www.nsasupermercados.com.br/produto/55340/oleo-de-soja-soya-900-ml
    ('7891107101621', 'ÓLEO DE SOJA SOYA 900 ML', 8.59, 0)
ON DUPLICATE KEY UPDATE codigo = produto.codigo;
