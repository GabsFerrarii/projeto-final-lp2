package br.ufrn.lp2.reservaespacos.config;

import br.ufrn.lp2.reservaespacos.ReservaEspacosApiApplication;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataSeederTests {

    @TempDir
    Path temporaryDirectory;

    @Test
    void criaAdministradorPadraoDeFormaIdempotenteNoPerfilDev() {
        String databasePath = temporaryDirectory.resolve("seeder-dev-test")
            .toAbsolutePath().toString().replace('\\', '/');
        String jdbcUrl = "jdbc:h2:file:" + databasePath;

        try (ConfigurableApplicationContext app = startDevApplication(jdbcUrl)) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            assertEquals(1, usuarios.findByPerfilAdministradorAtivoTrue().size());
        }

        try (ConfigurableApplicationContext app = startDevApplication(jdbcUrl)) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            assertEquals(1, usuarios.findByPerfilAdministradorAtivoTrue().size());
        }
    }

    private ConfigurableApplicationContext startDevApplication(String jdbcUrl) {
        return SpringApplication.run(ReservaEspacosApiApplication.class,
            "--spring.profiles.active=dev",
            "--spring.main.web-application-type=none",
            "--spring.datasource.url=" + jdbcUrl,
            "--spring.jpa.hibernate.ddl-auto=update",
            "--spring.h2.console.enabled=false");
    }
}

