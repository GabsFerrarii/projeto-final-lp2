package br.ufrn.lp2.reservaespacos.config;

import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final String senha;

    public DataSeeder(UsuarioRepository usuarioRepository, UsuarioService usuarioService,
                      @Value("${app.dev.admin.senha:}") String senha) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        var administradores = usuarioRepository.findByPerfilAdministradorAtivoTrue();
        var comLogin = administradores.stream()
            .filter(usuario -> usuario.getLogin() != null && usuario.estaAtivoComoAdmin())
            .findFirst();
        if (comLogin.isPresent()) {
            log.info("Administrador de desenvolvimento existente. Login: {}", comLogin.get().getLogin());
            return;
        }
        if (administradores.stream().anyMatch(usuario -> usuario.getLogin() == null)) {
            log.warn("Ha administrador sem login; a conta antiga requer migracao manual");
        }
        if (senha.length() >= 8) {
            Usuario admin = usuarioService.cadastrar("Administrador", senha);
            PerfilAdministrador perfil = new PerfilAdministrador(admin, LocalDate.now());
            admin.setPerfilAdministrador(perfil);
            usuarioRepository.saveAndFlush(admin);
            log.info("Administrador de desenvolvimento criado. Login: {}", admin.getLogin());
        }
    }
}

