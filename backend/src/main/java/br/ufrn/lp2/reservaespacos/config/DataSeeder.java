package br.ufrn.lp2.reservaespacos.config;

import br.ufrn.lp2.reservaespacos.domain.Auditorio;
import br.ufrn.lp2.reservaespacos.domain.Bolsa;
import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.repository.BolsaRepository;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final EspacoRepository espacoRepository;
    private final BolsaRepository bolsaRepository;
    private final PasswordEncoder passwordEncoder;
    private final String senha;

    public DataSeeder(
        UsuarioRepository usuarioRepository,
        UsuarioService usuarioService,
        EspacoRepository espacoRepository,
        BolsaRepository bolsaRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.dev.admin.senha:}") String senha
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.espacoRepository = espacoRepository;
        this.bolsaRepository = bolsaRepository;
        this.passwordEncoder = passwordEncoder;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdministrador();
        seedDadosIniciais();
    }

    private void seedAdministrador() {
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

    private void seedDadosIniciais() {
        Usuario joamerson = buscarOuCriarUsuario("Joamerson Islan", "joamerson", "james1234");
        VinculoAluno vinculoJoamerson = garantirVinculoAluno(
            joamerson,
            "20250039083",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
            true
        );

        Usuario gabriel = buscarOuCriarUsuario("Gabriel Ferreira", "ferreira", "gabriel1234");
        VinculoAluno vinculoGabriel = garantirVinculoAluno(
            gabriel,
            "20250035736",
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 12, 31),
            false
        );

        Usuario gibeon = buscarOuCriarUsuario("Gibeon Soares", "gibeon", "gibeon1234");
        VinculoProfessor vinculoGibeon = garantirVinculoProfessor(
            gibeon,
            "PROF-GIBEON",
            LocalDate.of(2025, 1, 1)
        );

        Map<String, Espaco> espacosPorNome = espacoRepository.findAll().stream()
            .collect(Collectors.toMap(Espaco::getNome, Function.identity(), (a, b) -> a));

        garantirSalaDeAula(espacosPorNome, "A101", "IMD", 40, 1, 25, false);
        garantirSalaDeAula(espacosPorNome, "A102", "IMD", 30, 2, 25, false);
        garantirSalaDeAula(espacosPorNome, "A103", "IMD", 40, 1, 20, true);

        garantirAuditorio(espacosPorNome, "B204", "IMD", 150, 2, true, true);
        garantirAuditorio(espacosPorNome, "B206", "IMD", 80, 1, false, false);

        Laboratorio labA104 = garantirLaboratorio(espacosPorNome, "A104", "IMD", 30, 1, true);
        Laboratorio labB321 = garantirLaboratorio(espacosPorNome, "B321", "IMD", 40, 0, true);

        garantirBolsa(vinculoGabriel, labA104, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), false);
        garantirBolsa(vinculoJoamerson, labB321, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), true);

        associarLaboratorioProfessor(gibeon, vinculoGibeon, labA104);
        associarLaboratorioProfessor(gibeon, vinculoGibeon, labB321);
    }

    private Usuario buscarOuCriarUsuario(String nome, String login, String senhaPura) {
        return usuarioRepository.findByLogin(login).orElseGet(() -> {
            Usuario usuario = new Usuario(nome, login, passwordEncoder.encode(senhaPura));
            return usuarioRepository.saveAndFlush(usuario);
        });
    }

    private VinculoAluno garantirVinculoAluno(
        Usuario usuario,
        String matricula,
        LocalDate dataInicio,
        LocalDate dataFim,
        boolean ativo
    ) {
        return usuario.getVinculos().stream()
            .filter(VinculoAluno.class::isInstance)
            .map(VinculoAluno.class::cast)
            .findFirst()
            .orElseGet(() -> {
                VinculoAluno vinculo = new VinculoAluno(usuario, matricula, dataInicio);
                vinculo.setDataFim(dataFim);
                vinculo.setAtivo(ativo);
                usuario.getVinculos().add(vinculo);
                Usuario salvo = usuarioRepository.saveAndFlush(usuario);
                return (VinculoAluno) salvo.getVinculos().getLast();
            });
    }

    private VinculoProfessor garantirVinculoProfessor(Usuario usuario, String matricula, LocalDate dataInicio) {
        return usuario.getVinculos().stream()
            .filter(VinculoProfessor.class::isInstance)
            .map(VinculoProfessor.class::cast)
            .findFirst()
            .orElseGet(() -> {
                VinculoProfessor vinculo = new VinculoProfessor(usuario, matricula, dataInicio);
                usuario.getVinculos().add(vinculo);
                Usuario salvo = usuarioRepository.saveAndFlush(usuario);
                return (VinculoProfessor) salvo.getVinculos().getLast();
            });
    }

    private void garantirSalaDeAula(
        Map<String, Espaco> existentes,
        String nome,
        String departamento,
        int capacidade,
        int qtdProjetores,
        int area,
        boolean reservado
    ) {
        if (existentes.containsKey(nome)) {
            return;
        }
        SalaDeAula sala = new SalaDeAula(nome, departamento, capacidade, qtdProjetores, area);
        sala.setReservado(reservado);
        espacoRepository.save(sala);
    }

    private void garantirAuditorio(
        Map<String, Espaco> existentes,
        String nome,
        String departamento,
        int capacidade,
        int qtdProjetores,
        boolean possuiSistemaDeSom,
        boolean reservado
    ) {
        if (existentes.containsKey(nome)) {
            return;
        }
        Auditorio auditorio = new Auditorio(nome, departamento, capacidade, qtdProjetores, possuiSistemaDeSom);
        auditorio.setReservado(reservado);
        espacoRepository.save(auditorio);
    }

    private Laboratorio garantirLaboratorio(
        Map<String, Espaco> existentes,
        String nome,
        String departamento,
        int capacidade,
        int qtdProjetores,
        boolean reservado
    ) {
        Espaco existente = existentes.get(nome);
        if (existente instanceof Laboratorio lab) {
            return lab;
        }
        Laboratorio lab = new Laboratorio(nome, departamento, capacidade, qtdProjetores);
        lab.setReservado(reservado);
        return espacoRepository.save(lab);
    }

    private void garantirBolsa(
        VinculoAluno aluno,
        Laboratorio laboratorio,
        LocalDate dataInicio,
        LocalDate dataFim,
        boolean ativa
    ) {
        if (bolsaRepository.findByAlunoId(aluno.getId()).isPresent()) {
            return;
        }
        Bolsa bolsa = new Bolsa(aluno, laboratorio, dataInicio);
        bolsa.setDataFim(dataFim);
        if (!ativa) {
            bolsa.inativar();
        }
        aluno.setBolsa(bolsa);
        bolsaRepository.save(bolsa);
    }

    private void associarLaboratorioProfessor(Usuario usuario, VinculoProfessor professor, Laboratorio laboratorio) {
        if (!professor.getLaboratorios().contains(laboratorio)) {
            professor.getLaboratorios().add(laboratorio);
            usuarioRepository.save(usuario);
        }
    }
}
