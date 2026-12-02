package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.BloqueioService;
import br.ufrn.lp2.reservaespacos.service.EspacoService;
import br.ufrn.lp2.reservaespacos.service.ReservaService;
import br.ufrn.lp2.reservaespacos.service.SolicitacaoDesbloqueioService;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:solicitacao-controller-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class SolicitacaoDesbloqueioControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EspacoService espacoService;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private BloqueioService bloqueioService;

    @Autowired
    private SolicitacaoDesbloqueioService solicitacaoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
    }

    @Test
    void postAvaliarAplicaDiasPenalidadeCustomizadoQuandoInformado() throws Exception {
        Usuario aluno = usuarioService.cadastrar("Aluno Penalidade", "senha1234");
        usuarioService.cadastrarVinculoAluno(aluno.getId(), "20269902", LocalDate.now());

        Usuario admin = usuarioService.cadastrar("Admin Penalidade", "senha1234");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        usuarioRepository.save(admin);

        SalaDeAula sala = (SalaDeAula) espacoService.cadastrar(
            new SalaDeAula("Sala Penalidade", "IMD", 30, 1, 45)
        );
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        Reserva reserva = reservaService.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(2), 10);
        reservaService.aprovar(reserva.getId(), admin.getId());
        Bloqueio bloqueio = bloqueioService.registrarNaoComparecimento(reserva.getId());
        SolicitacaoDesbloqueio solicitacao = solicitacaoService.solicitar(
            aluno.getId(), bloqueio.getId(), "Justificativa"
        );

        String bodyInvalido = """
            {
              "administradorId": "%s",
              "acatar": false,
              "parecer": "Caso grave",
              "diasPenalidade": 0
            }
            """.formatted(admin.getId());

        mockMvc.perform(post("/api/solicitacoes-desbloqueio/{id}/avaliar", solicitacao.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyInvalido))
            .andExpect(status().isBadRequest());

        String bodyCustomizado = """
            {
              "administradorId": "%s",
              "acatar": false,
              "parecer": "Reincidencia grave",
              "diasPenalidade": 45
            }
            """.formatted(admin.getId());

        mockMvc.perform(post("/api/solicitacoes-desbloqueio/{id}/avaliar", solicitacao.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyCustomizado))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("REJEITADA"))
            .andExpect(jsonPath("$.statusBloqueio").value("CUMPRINDO_PENALIDADE"))
            .andExpect(jsonPath("$.prazoPenalidadeDias").value(45));

        assertEquals(45, bloqueioService.buscar(bloqueio.getId()).getPrazoPenalidadeDias());
    }

    @Test
    void postAvaliarSemDiasPenalidadeAplicaPrazoPadrao() throws Exception {
        Usuario aluno = usuarioService.cadastrar("Aluno Padrao", "senha1234");
        usuarioService.cadastrarVinculoAluno(aluno.getId(), "20269903", LocalDate.now());

        Usuario admin = usuarioService.cadastrar("Admin Padrao", "senha1234");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        usuarioRepository.save(admin);

        SalaDeAula sala = (SalaDeAula) espacoService.cadastrar(
            new SalaDeAula("Sala Padrao", "IMD", 30, 1, 45)
        );
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        Reserva reserva = reservaService.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(2), 10);
        reservaService.aprovar(reserva.getId(), admin.getId());
        Bloqueio bloqueio = bloqueioService.registrarNaoComparecimento(reserva.getId());
        SolicitacaoDesbloqueio solicitacao = solicitacaoService.solicitar(
            aluno.getId(), bloqueio.getId(), "Justificativa"
        );

        String bodyPadrao = """
            {
              "administradorId": "%s",
              "acatar": false,
              "parecer": "Indeferida"
            }
            """.formatted(admin.getId());

        mockMvc.perform(post("/api/solicitacoes-desbloqueio/{id}/avaliar", solicitacao.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyPadrao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("REJEITADA"))
            .andExpect(jsonPath("$.statusBloqueio").value("CUMPRINDO_PENALIDADE"))
            .andExpect(jsonPath("$.prazoPenalidadeDias").value(Bloqueio.DIAS_PENALIDADE_PADRAO));
    }
}

