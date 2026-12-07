# PDV MVP

Aplicativo de caixa com **Java SE 21, Swing e MySQL 8.4**.

- **Caixa** — adicione produtos pelo código, informe a quantidade, remova itens ou cancele o carrinho. Ao receber em dinheiro, o sistema calcula o troco e grava a venda junto com a baixa de estoque.
- **Produtos** — procure por código ou nome, cadastre produtos, edite nome e preço e registre entradas ou saídas de estoque. Para dar entrada em 10 unidades, informe `10`. Para retirar 3, informe `-3`.
- **Vendas** — consulte as últimas 100 vendas e abra os itens com os nomes e preços praticados na data da operação.

## Executar

Requisitos de desenvolvimento local: JDK 21, Maven 3.9+ e Docker com Compose. Na raiz do projeto:

```sh
docker compose up -d --wait
export PDV_DB_PASSWORD=pdv_local
mvn compile exec:java
```

Na aba **Caixa**, experimente adicionar duas unidades do produto `1001` (Café 500 g) e pagar com `50,00`. O total será R$ 37,80 e o troco será R$ 12,20. O catálogo de demonstração também contém `1002` (Leite) e `1003` (Pão de forma).

As credenciais do Compose são para desenvolvimento local. Para usar um MySQL próprio, crie um banco e um usuário, aplique `sql/01-schema.sql` e, se desejar o catálogo de exemplo, `sql/02-demo.sql`. Configure `PDV_DB_URL` (padrão `jdbc:mysql://localhost:3306/pdv`), `PDV_DB_USER` (padrão `pdv`) e `PDV_DB_PASSWORD`. O Compose aplica os scripts somente na inicialização de um volume vazio.

Quem já usava o PDV pode reaproveitar o banco. As novas telas usam as tabelas existentes.

Para abrir a interface de terminal:

```sh
mvn -Dpdv.classe.principal=br.com.pdv.terminal.PdvTerminal compile exec:java
```

## Testar

```sh
mvn test
```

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
