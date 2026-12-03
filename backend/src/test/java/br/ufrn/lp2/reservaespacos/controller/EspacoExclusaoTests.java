package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.EspacoService;
import br.ufrn.lp2.reservaespacos.service.ReservaService;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:espaco-exclusao-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class EspacoExclusaoTests {
    @Autowired private WebApplicationContext context;
    @Autowired private EspacoService espacos;
    @Autowired private EspacoRepository espacoRepository;
    @Autowired private UsuarioService usuarios;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ReservaService reservas;
    @Autowired private EntityManager entityManager;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void somenteAdminExcluiEspacoSemHistorico() throws Exception {
        Usuario admin = administrador();
        Usuario comum = usuarios.cadastrar("Usuario Exclusao", "senha1234");
        var sala = espacos.cadastrar(new SalaDeAula("Sala Exclusao", "IMD", 30, 1, 40));

        mvc.perform(delete("/api/espacos/{id}", sala.getId())
                .with(user(comum.getLogin()).roles("USUARIO")).with(csrf()))
            .andExpect(status().isForbidden());
        assertTrue(espacoRepository.existsById(sala.getId()));

        mvc.perform(delete("/api/espacos/{id}", sala.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf()))
            .andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        assertTrue(espacoRepository.existsById(sala.getId()));
        assertTrue(espacoRepository.findById(sala.getId()).orElseThrow().isExcluido());
        assertThrows(RecursoNaoEncontradoException.class, () -> espacos.buscar(sala.getId()));
        assertFalse(espacos.listar().stream().anyMatch(item -> item.getId().equals(sala.getId())));
    }

    @Test
    void reservaFuturaMesmoCanceladaImpedeExcluirEspaco() throws Exception {
        Usuario admin = administrador();
        Usuario aluno = usuarios.cadastrar("Aluno Exclusao", "senha1234");
        usuarios.cadastrarVinculoAluno(aluno.getId(), "EXCL-001", LocalDate.now());
        var sala = espacos.cadastrar(new SalaDeAula("Sala Historico", "IMD", 30, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().plusDays(3);
        var reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);
        reservas.cancelar(reserva.getId(), aluno.getId());

        mvc.perform(delete("/api/espacos/{id}", sala.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf()))
            .andExpect(status().isForbidden());
        assertTrue(espacoRepository.existsById(sala.getId()));
    }

    @Test
    void reservaAntigaCanceladaPermiteExcluirSemApagarHistorico() throws Exception {
        Usuario admin = administrador();
        Usuario aluno = usuarios.cadastrar("Aluno Historico", "senha1234");
        usuarios.cadastrarVinculoAluno(aluno.getId(), "EXCL-002", LocalDate.now());
        var sala = espacos.cadastrar(new SalaDeAula("Sala Antiga", "IMD", 30, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().minusDays(3);
        var reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);
        reservas.cancelar(reserva.getId(), aluno.getId());

        mvc.perform(delete("/api/espacos/{id}", sala.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf()))
            .andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        assertTrue(espacoRepository.findById(sala.getId()).orElseThrow().isExcluido());
        assertTrue(reservas.buscar(reserva.getId()).getEspaco().getId().equals(sala.getId()));
    }

    @Test
    void solicitacaoAntigaAindaPendenteImpedeExclusao() throws Exception {
        Usuario admin = administrador();
        Usuario aluno = usuarios.cadastrar("Aluno Pendente", "senha1234");
        usuarios.cadastrarVinculoAluno(aluno.getId(), "EXCL-003", LocalDate.now());
        var sala = espacos.cadastrar(new SalaDeAula("Sala Pendente", "IMD", 30, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().minusDays(2);
        reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);

        mvc.perform(delete("/api/espacos/{id}", sala.getId())
                .with(user(admin.getLogin()).roles("ADMIN")).with(csrf()))
            .andExpect(status().isForbidden());
        assertFalse(espacoRepository.findById(sala.getId()).orElseThrow().isExcluido());
    }

    private Usuario administrador() {
        Usuario admin = usuarios.cadastrar("Admin Exclusao", "senha1234");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        return usuarioRepository.save(admin);
    }
}
