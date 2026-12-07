# PDV MVP

Aplicativo de caixa com **Java SE 21, Swing e MySQL 8.4**. O menu inicial abre as telas de Caixa, Produtos, Vendas e Bandeiras.

- **Caixa** — adicione produtos pelo código numérico com Enter, informe uma quantidade inteira positiva, remova itens ou cancele o carrinho. O último item aparece na faixa superior e o subtotal da venda no rodapé. Use Q para focar a quantidade, F2 para focar o código, F3 para consultar produtos por nome ou código, F4 para abrir o pagamento, F5 para remover o item selecionado e F7 para cancelar e Esc para voltar ao menu. A consulta preenche o código do produto selecionado. Pressione Enter no caixa para adicioná-lo à venda. A janela de pagamento permite escolher Dinheiro, Cartão ou Pix e calcula o troco nas vendas em dinheiro. Na janela de pagamento, use F1 para Dinheiro, F2 para Cartão e F3 para Pix. Use Tab para navegar entre os controles e Enter para confirmar. Em Cartão, escolha uma das bandeiras cadastradas. A bandeira escolhida aparece no histórico. Para cartão e Pix, o operador confirma manualmente o pagamento realizado fora do PDV. Ao receber em dinheiro, o sistema calcula o troco e grava a venda junto com a baixa de estoque.
- **Produtos** — procure por código ou nome, cadastre produtos, edite nome e preço e registre entradas ou saídas de estoque. Para dar entrada em 10 unidades, informe `10`. Para retirar 3, informe `-3`.
- **Bandeiras** — cadastre ou renomeie as bandeiras que aparecem no pagamento por cartão. Renomear uma bandeira preserva o nome gravado nas vendas anteriores.
- **Vendas** — consulte as últimas 100 vendas e abra os itens com os nomes e preços praticados na data da operação.

## Executar

Use JDK 21 e Maven 3.9+. Por padrão, o PDV conecta ao MySQL em `jdbc:mysql://localhost:3306/db_dev` com o usuário `admin` e senha vazia. Com o aplicativo rodando no Mac, o contêiner do MySQL deve publicar a porta 3306 para o Mac. Confira a porta publicada com `docker ps`.

Se o banco `db_dev` ainda não tem as tabelas do PDV, execute uma vez na raiz do projeto, substituindo `NOME_DO_CONTAINER` pelo nome real:

```sh
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/01-schema.sql
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/05-cadastro-bandeiras.sql
```

O script cria as tabelas ausentes. Se já usava uma versão anterior do PDV, atualize o banco existente antes de abrir a nova versão:

```sh
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/03-forma-pagamento.sql
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/04-dados-cartao.sql
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/05-cadastro-bandeiras.sql
```

Os scripts preservam os registros. A primeira atualização identifica como Dinheiro as vendas feitas antes da escolha de pagamento. As vendas antigas em cartão sem bandeira informada ficam com esse campo em branco. Se o seu usuário tem senha, execute o script com as credenciais configuradas para esse servidor. Para abrir a interface Swing:

```sh
mvn compile exec:java
```

Clique em **Testar conexão**, no rodapé do PDV, para confirmar o acesso ao banco e às tabelas. O teste informa se há falha de conexão, acesso negado ou tabelas ausentes.

Se a porta publicada for diferente, configure `PDV_DB_URL`. Por exemplo, para a porta 3307:

```sh
PDV_DB_URL=jdbc:mysql://localhost:3307/db_dev mvn compile exec:java
```

As variáveis `PDV_DB_URL`, `PDV_DB_USER` e `PDV_DB_PASSWORD` também permitem usar outra conexão. Se configuradas no Terminal ou na IDE, elas têm prioridade sobre os padrões.

### Banco de demonstração

O Compose do projeto oferece um banco independente com produtos de exemplo. Use-o quando a porta 3306 estiver livre:

```sh
docker compose up -d --wait
export PDV_DB_URL=jdbc:mysql://localhost:3306/pdv
export PDV_DB_USER=pdv
export PDV_DB_PASSWORD=pdv_local
mvn compile exec:java
```

Na tela **Caixa**, experimente adicionar duas unidades do produto `1001` (Café 500 g) e pagar com `50,00`. O total será R$ 37,80 e o troco será R$ 12,20. O Compose aplica os scripts do catálogo somente na inicialização de um volume vazio.

Para abrir a interface de terminal:

```sh
mvn -Dpdv.classe.principal=br.com.pdv.terminal.PdvTerminal compile exec:java
```

Na tela **Caixa**, pressione **F10** para escolher ou trocar a logo do mercado. A imagem PNG ou JPG aparece ao lado do painel de código e quantidade. O PDV guarda a escolha neste computador e lê a imagem do local selecionado.

## Importar catálogo de referência

O arquivo `sql/catalogo-produtos-ean13.sql` inclui 50 produtos com EAN-13, descrição, preço unitário de referência e link da loja consultada. Os novos produtos entram com estoque zero. Cadastros existentes conservam a descrição, o preço e o estoque.

Depois de criar as tabelas, execute na raiz do projeto, usando o nome e as credenciais do seu contêiner:

```sh
docker exec -i NOME_DO_CONTAINER mysql -u admin db_dev < sql/catalogo-produtos-ean13.sql
```

Use a tela **Produtos** para ajustar preços e registrar o estoque real antes de vender.

## Testar

```sh
mvn test
```

Para atualizar um volume de demonstração já existente, execute os scripts de atualização com `docker compose exec -T mysql mysql -u pdv -ppdv_local pdv`, redirecionando cada arquivo SQL conforme mostrado acima.

Os testes unitários rodam sem MySQL. Para executar também os testes de integração, use um **banco descartável** inicializado com os dois scripts SQL e com as variáveis de conexão configuradas. A suíte usa o catálogo de exemplo, grava vendas e simula uma falha de persistência com uma restrição temporária no banco.

```sh
PDV_TESTE_MYSQL=1 mvn test
```

## Organização do código

- `dominio` concentra preços, quantidade, total, pagamento e troco.
- `aplicacao` coordena a finalização e declara as interfaces de catálogo, cadastro e histórico de vendas.
- `infraestrutura` implementa essas interfaces com JDBC. A baixa condicional evita estoque negativo em vendas concorrentes. Se uma etapa do registro falhar, a transação é revertida.
- `swing` contém as telas e executa chamadas ao banco em segundo plano.
- `terminal` recebe as ações do operador e exibe o carrinho e o resultado da venda.
