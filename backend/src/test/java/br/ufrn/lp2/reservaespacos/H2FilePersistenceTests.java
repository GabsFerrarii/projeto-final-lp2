package br.ufrn.lp2.reservaespacos;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2FilePersistenceTests {

    @TempDir
    Path temporaryDirectory;

    @Test
    void retainsDataAcrossApplicationRestarts() throws SQLException {
        String databasePath = temporaryDirectory.resolve("persistence-test")
            .toAbsolutePath().toString().replace('\\', '/');
        String jdbcUrl = "jdbc:h2:file:" + databasePath;

        try (ConfigurableApplicationContext application = startApplication(jdbcUrl)) {
            DataSource dataSource = application.getBean(DataSource.class);
            try (var connection = dataSource.getConnection();
                 var statement = connection.createStatement()) {
                statement.execute("CREATE TABLE persistence_probe (probe_text VARCHAR(32) NOT NULL)");
                statement.executeUpdate("INSERT INTO persistence_probe (probe_text) VALUES ('preserved')");
            }
        }

        assertTrue(Files.exists(Path.of(databasePath + ".mv.db")));

        try (ConfigurableApplicationContext application = startApplication(jdbcUrl)) {
            DataSource dataSource = application.getBean(DataSource.class);
            try (var connection = dataSource.getConnection();
                 var statement = connection.createStatement();
                 var result = statement.executeQuery("SELECT probe_text FROM persistence_probe")) {
                assertTrue(result.next());
                assertEquals("preserved", result.getString(1));
            }
        }
    }

    private ConfigurableApplicationContext startApplication(String jdbcUrl) {
        return SpringApplication.run(ReservaEspacosApiApplication.class,
            "--spring.main.web-application-type=none",
            "--spring.datasource.url=" + jdbcUrl,
            "--spring.jpa.hibernate.ddl-auto=none",
            "--spring.h2.console.enabled=false");
    }
}
