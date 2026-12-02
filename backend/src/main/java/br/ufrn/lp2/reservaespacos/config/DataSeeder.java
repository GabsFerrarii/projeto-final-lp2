package br.ufrn.lp2.reservaespacos.config;

import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;

    public DataSeeder(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByPerfilAdministradorAtivoTrue().isEmpty()) {
            Usuario admin = new Usuario("admin", "admin123");
            PerfilAdministrador perfil = new PerfilAdministrador(admin, LocalDate.now());
            admin.setPerfilAdministrador(perfil);
            usuarioRepository.save(admin);
        }
    }
}

