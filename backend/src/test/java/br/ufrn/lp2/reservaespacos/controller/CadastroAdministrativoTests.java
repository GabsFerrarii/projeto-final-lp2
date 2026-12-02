package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Bolsa;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import br.ufrn.lp2.reservaespacos.domain.VinculoProfessor;
import br.ufrn.lp2.reservaespacos.repository.BolsaRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.EspacoService;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cadastro-admin-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false"
})
@Transactional
class CadastroAdministrativoTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EspacoService espacoService;

    @Autowired
    private BolsaRepository bolsaRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
    }

    @Test
    void apenasAdminCadastraUsuarioComLoginGerado() throws Exception {
        Usuario admin = criarAdmin("Admin Cadastro");
        Usuario comum = usuarioService.cadastrar("Usuario Comum Cadastro", "senha1234");
        String body = "{\"nome\":\"Sérgio Victor dos Santos\",\"senha\":\"senha1234\",\"login\":\"admin\"}";

        mockMvc.perform(post("/api/usuarios").with(user(comum.getLogin()).roles("USUARIO"))
                .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/usuarios").with(user(admin.getLogin()).roles("ADMIN"))
                .with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.login").value("sergio.santos"))
            .andExpect(jsonPath("$.administradorAtivo").value(false))
            .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void adminNomeiaNovoAdminEReativaPerfilRevogadoSemViolarUnicidade() throws Exception {
        Usuario admin = criarAdmin("Admin Principal");
        Usuario comum = usuarioService.cadastrar("Usuario Comum", "senha1234");

        mockMvc.perform(post("/api/usuarios/{id}/administrador", comum.getId())
                .with(user(comum.getLogin()).roles("USUARIO")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + comum.getId() + "\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/usuarios/{id}/administrador", comum.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + admin.getId() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.administradorAtivo").value(true));

        entityManager.flush();

        Usuario atualizado = usuarioService.buscar(comum.getId());
        atualizado.getPerfilAdministrador().setAtivo(false);
        atualizado.getPerfilAdministrador().setDataRevogacao(LocalDate.now().minusDays(1));
        usuarioRepository.saveAndFlush(atualizado);

        assertFalse(usuarioService.buscar(comum.getId()).estaAtivoComoAdmin());

        mockMvc.perform(post("/api/usuarios/{id}/administrador", comum.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + admin.getId() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.administradorAtivo").value(true));

        entityManager.flush();
        assertTrue(usuarioService.buscar(comum.getId()).estaAtivoComoAdmin());
    }

    @Test
    void adminVinculaBolsaInativaEReativaSemDuplicarAlunoId() throws Exception {
        Usuario admin = criarAdmin("Admin Bolsas");
        Usuario usuarioAluno = usuarioService.cadastrar("Aluno Bolsista", "senha1234");
        VinculoAluno vinculoAluno = usuarioService.cadastrarVinculoAluno(
                usuarioAluno.getId(), "20261111", LocalDate.now());
        Laboratorio lab1 = (Laboratorio) espacoService.cadastrar(
                new Laboratorio("Lab 1", "IMD", 20, 1));
        Laboratorio lab2 = (Laboratorio) espacoService.cadastrar(
                new Laboratorio("Lab 2", "IMD", 25, 1));

        String bodyLab1 = """
                {
                  "administradorId": "%s",
                  "alunoId": "%s",
                  "laboratorioId": "%s",
                  "dataInicio": "%s"
                }
                """.formatted(admin.getId(), vinculoAluno.getId(), lab1.getId(), LocalDate.now());

        mockMvc.perform(post("/api/bolsas")
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyLab1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.laboratorioId").value(lab1.getId().toString()));

        entityManager.flush();
        Bolsa bolsaSalva = bolsaRepository.findByAlunoId(vinculoAluno.getId()).orElseThrow();
        UUID bolsaId = bolsaSalva.getId();

        assertTrue(lab1.podeSerReservadoPor(usuarioService.buscar(usuarioAluno.getId())));

        mockMvc.perform(get("/api/bolsas").with(user(admin.getLogin()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(bolsaId.toString()));

        mockMvc.perform(post("/api/bolsas/{id}/inativar", bolsaId)
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + admin.getId() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        entityManager.flush();
        assertFalse(lab1.podeSerReservadoPor(usuarioService.buscar(usuarioAluno.getId())));

        String bodyLab2 = """
                {
                  "administradorId": "%s",
                  "alunoId": "%s",
                  "laboratorioId": "%s",
                  "dataInicio": "%s"
                }
                """.formatted(admin.getId(), vinculoAluno.getId(), lab2.getId(), LocalDate.now());

        mockMvc.perform(post("/api/bolsas")
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyLab2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(bolsaId.toString()))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.laboratorioId").value(lab2.getId().toString()));

        entityManager.flush();
        assertTrue(lab2.podeSerReservadoPor(usuarioService.buscar(usuarioAluno.getId())));
    }

    @Test
    void adminAssociaLaboratorioAoVinculoProfessorDeFormaIdempotente() throws Exception {
        Usuario admin = criarAdmin("Admin Labs");
        Usuario usuarioProfessor = usuarioService.cadastrar("Professor X", "senha1234");
        usuarioService.cadastrarVinculoProfessor(
                usuarioProfessor.getId(), "PROF-001", LocalDate.now());
        Laboratorio lab = (Laboratorio) espacoService.cadastrar(
                new Laboratorio("Lab Pesquisa", "DIMAp", 15, 1));

        assertFalse(lab.podeSerReservadoPor(usuarioProfessor));

        String url = "/api/usuarios/" + usuarioProfessor.getId()
                + "/vinculos/professor/laboratorios/" + lab.getId();

        mockMvc.perform(post(url)
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + admin.getId() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("PROFESSOR"));

        mockMvc.perform(post(url)
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"administradorId\":\"" + admin.getId() + "\"}"))
                .andExpect(status().isOk());

        entityManager.flush();
        VinculoProfessor atualizado = (VinculoProfessor) usuarioService
                .listarVinculos(usuarioProfessor.getId()).getFirst();
        assertEquals(1, atualizado.getLaboratorios().size());
        assertTrue(lab.podeSerReservadoPor(usuarioService.buscar(usuarioProfessor.getId())));
    }

    private Usuario criarAdmin(String nome) {
        Usuario admin = usuarioService.cadastrar(nome, "senha1234");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        return usuarioRepository.save(admin);
    }
}
