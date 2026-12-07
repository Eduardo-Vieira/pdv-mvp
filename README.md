# PDV MVP

Caixa de terminal em Java SE 21 com MySQL 8.4. O operador busca produtos pelo código, monta ou cancela um carrinho e recebe em dinheiro. Ao finalizar, o sistema registra o total, o valor recebido, o troco e os preços praticados, além de baixar o estoque na mesma transação.

## Executar

Requisitos de desenvolvimento local: JDK 21, Maven 3.9+ e Docker com Compose. Na raiz do projeto:

```sh
docker compose up -d --wait
export PDV_DB_PASSWORD=pdv_local
mvn compile exec:java
```

Experimente adicionar duas unidades do produto `1001` (Café 500 g) e pagar com `50,00`. O total será R$ 37,80 e o troco será R$ 12,20. O catálogo de demonstração também contém `1002` (Leite) e `1003` (Pão de forma).

As credenciais do Compose são para desenvolvimento local. Para usar um MySQL próprio, crie um banco e um usuário, aplique `sql/01-schema.sql` e, se desejar o catálogo de exemplo, `sql/02-demo.sql`. Configure `PDV_DB_URL` (padrão `jdbc:mysql://localhost:3306/pdv`), `PDV_DB_USER` (padrão `pdv`) e `PDV_DB_PASSWORD`. O Compose aplica os scripts somente na inicialização de um volume vazio.

## Testar

```sh
mvn test
```

Os testes unitários rodam sem MySQL. Para executar também os testes de integração, use um **banco descartável** inicializado com os dois scripts SQL e com as variáveis de conexão configuradas. O teste de venda efetiva grava uma venda e consome duas unidades de café.

```sh
PDV_TESTE_MYSQL=1 mvn test
```

## Organização do código

- `dominio` concentra preços, quantidade, total, pagamento e troco.
- `aplicacao` coordena a finalização e declara as interfaces de catálogo e registro de vendas.
- `infraestrutura` implementa essas interfaces com JDBC. A baixa condicional evita estoque negativo em vendas concorrentes. Se uma etapa do registro falhar, a transação é revertida.
- `terminal` recebe as ações do operador e exibe o carrinho e o resultado da venda.
