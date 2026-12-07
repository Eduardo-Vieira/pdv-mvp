package br.com.pdv.infraestrutura;

import com.mysql.cj.jdbc.MysqlDataSource;
import javax.sql.DataSource;

public final class ConexaoMySql {
    private ConexaoMySql() {}

    public static DataSource porAmbiente() {
        var fonte = new MysqlDataSource();
        fonte.setURL(System.getenv().getOrDefault("PDV_DB_URL", "jdbc:mysql://localhost:3306/db_dev"));
        fonte.setUser(System.getenv().getOrDefault("PDV_DB_USER", "admin"));
        fonte.setPassword(System.getenv().getOrDefault("PDV_DB_PASSWORD", ""));
        return fonte;
    }
}
