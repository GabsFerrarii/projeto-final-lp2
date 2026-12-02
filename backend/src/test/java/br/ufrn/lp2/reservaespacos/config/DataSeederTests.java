package br.ufrn.lp2.reservaespacos.config;

import br.ufrn.lp2.reservaespacos.ReservaEspacosApiApplication;
import br.ufrn.lp2.reservaespacos.repository.BolsaRepository;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.springframework.security.crypto.password.PasswordEncoder;

class DataSeederTests {

    @TempDir
    Path temporaryDirectory;

    @Test
    void criaAdministradorPadraoDeFormaIdempotenteNoPerfilDev() {
        String databasePath = temporaryDirectory.resolve("seeder-dev-test")
            .toAbsolutePath().toString().replace('\\', '/');
        String jdbcUrl = "jdbc:h2:file:" + databasePath;

        java.util.UUID adminId;
        try (ConfigurableApplicationContext app = startDevApplication(jdbcUrl)) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            EspacoRepository espacos = app.getBean(EspacoRepository.class);
            BolsaRepository bolsas = app.getBean(BolsaRepository.class);
            assertEquals(1, usuarios.findByPerfilAdministradorAtivoTrue().size());
            adminId = usuarios.findByPerfilAdministradorAtivoTrue().getFirst().getId();
            assertEquals("administrador", usuarios.findByPerfilAdministradorAtivoTrue().getFirst().getLogin());
            assertTrue(app.getBean(PasswordEncoder.class).matches("senha-teste-123",
                usuarios.findByPerfilAdministradorAtivoTrue().getFirst().getSenha()));
            assertTrue(usuarios.findByLogin("joamerson").isPresent());
            assertTrue(usuarios.findByLogin("ferreira").isPresent());
            assertTrue(usuarios.findByLogin("gibeon").isPresent());
            assertEquals(7, espacos.count());
            assertEquals(2, bolsas.count());
            assertEquals(1, bolsas.findByAtivoTrue().size());
        }

        try (ConfigurableApplicationContext app = startDevApplication(jdbcUrl)) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            EspacoRepository espacos = app.getBean(EspacoRepository.class);
            BolsaRepository bolsas = app.getBean(BolsaRepository.class);
            assertEquals(1, usuarios.findByPerfilAdministradorAtivoTrue().size());
            assertEquals(adminId, usuarios.findByPerfilAdministradorAtivoTrue().getFirst().getId());
            assertEquals("administrador", usuarios.findByPerfilAdministradorAtivoTrue().getFirst().getLogin());
            assertEquals(7, espacos.count());
            assertEquals(2, bolsas.count());
            assertEquals(1, bolsas.findByAtivoTrue().size());
        }
    }

    @Test
    void contaAdministradoraLegadaFicaIntactaENovoAdminRecebeLogin() {
        String jdbcUrl = "jdbc:h2:file:" + temporaryDirectory.resolve("legacy-dev-test")
            .toAbsolutePath().toString().replace('\\', '/');
        java.util.UUID legadoId;
        try (ConfigurableApplicationContext app = SpringApplication.run(ReservaEspacosApiApplication.class,
                "--spring.profiles.active=dev",
                "--spring.main.web-application-type=none",
                "--spring.datasource.url=" + jdbcUrl,
                "--spring.jpa.hibernate.ddl-auto=update",
                "--app.dev.admin.senha=",
                "--spring.h2.console.enabled=false")) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            Usuario legado = new Usuario("Admin Legado", app.getBean(PasswordEncoder.class).encode("senha-legada"));
            legado.setPerfilAdministrador(new PerfilAdministrador(legado, LocalDate.now()));
            legadoId = usuarios.saveAndFlush(legado).getId();
        }
        try (ConfigurableApplicationContext app = startDevApplication(jdbcUrl)) {
            UsuarioRepository usuarios = app.getBean(UsuarioRepository.class);
            assertEquals(2, usuarios.findByPerfilAdministradorAtivoTrue().size());
            assertNull(usuarios.findById(legadoId).orElseThrow().getLogin());
            assertEquals("administrador", usuarios.findByLogin("administrador").orElseThrow().getLogin());
        }
    }

    private ConfigurableApplicationContext startDevApplication(String jdbcUrl) {
        return SpringApplication.run(ReservaEspacosApiApplication.class,
            "--spring.profiles.active=dev",
            "--spring.main.web-application-type=none",
            "--spring.datasource.url=" + jdbcUrl,
            "--spring.jpa.hibernate.ddl-auto=update",
            "--app.dev.admin.senha=senha-teste-123",
            "--spring.h2.console.enabled=false");
    }
}

