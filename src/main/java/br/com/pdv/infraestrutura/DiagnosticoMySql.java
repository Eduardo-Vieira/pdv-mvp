package br.com.pdv.infraestrutura;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public final class DiagnosticoMySql {
    public record Resultado(String mensagem, boolean pronto) {}

    private final DataSource fonte;

    public DiagnosticoMySql(DataSource fonte) {
        this.fonte = fonte;
    }

    public Resultado verificar() {
        try (var conexao = fonte.getConnection(); var consulta = conexao.createStatement()) {
            consulta.setQueryTimeout(5);
            var ausentes = new ArrayList<String>();
            for (String tabela : List.of("produto", "venda", "item_venda", "bandeira_cartao")) {
                String coluna = tabela.equals("venda") ? "forma_pagamento, bandeira_cartao" : "1";
                try (var linhas = consulta.executeQuery("SELECT " + coluna + " FROM " + tabela + " LIMIT 0")) {
                    // O MySQL valida a tabela e o acesso sem retornar dados.
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1054 && tabela.equals("venda")) {
                        return new Resultado("Conexão estabelecida. Atualize o banco com "
                                + "sql/03-forma-pagamento.sql e sql/04-dados-cartao.sql.", false);
                    }
                    if (e.getErrorCode() != 1146 && e.getErrorCode() != 1109) {
                        return new Resultado("Conexão estabelecida, mas não foi possível consultar a tabela "
                                + tabela + ". Confira as permissões do usuário do MySQL.", false);
                    }
                    ausentes.add(tabela);
                }
            }
            String banco = conexao.getCatalog();
            if (!ausentes.isEmpty()) {
                return new Resultado("Conexão estabelecida com " + banco + ". Tabelas ausentes: "
                        + String.join(", ", ausentes) + ". Para as tabelas de venda e produtos, execute "
                        + "sql/01-schema.sql. Para bandeiras, execute sql/05-cadastro-bandeiras.sql.", false);
            }
            return new Resultado("Conexão OK com " + banco + ". As tabelas do PDV estão acessíveis.", true);
        } catch (SQLException e) {
            String mensagem = switch (e.getErrorCode()) {
                case 1044, 1045, 1130 -> "Acesso negado pelo MySQL. Confira o usuário, a senha e as permissões.";
                case 1049 -> "Banco não encontrado. Confira o nome do banco na configuração.";
                default -> "Falha ao testar a conexão com o MySQL. Confira o contêiner e a porta publicada.";
            };
            return new Resultado(mensagem, false);
        }
    }
}
