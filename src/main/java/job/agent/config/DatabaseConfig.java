package job.agent.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Configuration
public class DatabaseConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${DB_ENCRYPTION_KEY:}")
    private String encryptionKey;

    @Bean
    public DataSource dataSource() {
        SQLiteDataSource base = new SQLiteDataSource();
        base.setUrl(url);
        if (encryptionKey.isBlank()) {
            return base;
        }
        // SQLCipher PRAGMA key applied per-connection (native lib required in prod)
        return new PragmaKeyDataSource(base, encryptionKey);
    }

    private static class PragmaKeyDataSource extends DelegatingDataSource {
        private final String key;

        PragmaKeyDataSource(DataSource delegate, String key) {
            super(delegate);
            this.key = key;
        }

        @Override
        public Connection getConnection() throws SQLException {
            Connection conn = super.getConnection();
            try {
                applyKey(conn);
            } catch (SQLException e) {
                conn.close();
                throw e;
            }
            return conn;
        }

        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            Connection conn = super.getConnection(username, password);
            try {
                applyKey(conn);
            } catch (SQLException e) {
                conn.close();
                throw e;
            }
            return conn;
        }

        private void applyKey(Connection conn) throws SQLException {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA key = '" + key.replace("'", "''") + "'");
            }
        }
    }
}
