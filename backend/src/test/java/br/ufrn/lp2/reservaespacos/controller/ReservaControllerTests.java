package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.EspacoService;
import br.ufrn.lp2.reservaespacos.service.ReservaService;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:reserva-controller-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class ReservaControllerTests {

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

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void postConcluirReservaAtivaRetornaConcluidaELiberaEspaco() throws Exception {
        Usuario aluno = usuarioService.cadastrar("Aluno Controller", "senha");
        usuarioService.cadastrarVinculoAluno(aluno.getId(), "20269901", LocalDate.now());

        Usuario admin = usuarioService.cadastrar("Admin Controller", "senha");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        usuarioRepository.save(admin);

        SalaDeAula sala = (SalaDeAula) espacoService.cadastrar(
            new SalaDeAula("Sala Controller", "IMD", 30, 1, 45)
        );
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        Reserva reserva = reservaService.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(2), 10);

        mockMvc.perform(post("/api/reservas/{id}/concluir", reserva.getId()))
            .andExpect(status().isForbidden());

        reservaService.aprovar(reserva.getId(), admin.getId());

        mockMvc.perform(post("/api/reservas/{id}/concluir", reserva.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(reserva.getId().toString()))
            .andExpect(jsonPath("$.situacao").value("CONCLUIDA"));

        assertFalse(espacoService.buscar(sala.getId()).isReservado());
    }

    @Test
    void postConcluirReservaInexistenteRetornaNotFound() throws Exception {
        mockMvc.perform(post("/api/reservas/{id}/concluir", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }
}

