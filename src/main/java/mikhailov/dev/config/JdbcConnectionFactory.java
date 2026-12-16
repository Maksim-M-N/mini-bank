package mikhailov.dev.config;

import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class JdbcConnectionFactory {
    private final DataSource dataSource;

    public JdbcConnectionFactory(String url, String username, String password) {
        this(new DriverManagerDataSource(url, username, password));
    }

    public JdbcConnectionFactory(DataSource dataSource) {
        this.dataSource = new TransactionAwareDataSourceProxy(dataSource);
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
