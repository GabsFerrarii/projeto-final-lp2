package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth-controller-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class AuthControllerTests {
    @Autowired WebApplicationContext context;
    @Autowired UsuarioRepository usuarios;
    @Autowired UsuarioService usuarioService;
    @Autowired PasswordEncoder encoder;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void loginSessaoLogoutHashERejeicaoDeUuid() throws Exception {
        Usuario ana = usuarioService.cadastrar("Ana Costa", "senha1234");
        assertTrue(encoder.matches("senha1234", usuarios.findById(ana.getId()).orElseThrow().getSenha()));
        assertNotEquals("senha1234", ana.getSenha());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"ana.costa\",\"senha\":\"senha1234\"}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"" + ana.getId() + "\",\"senha\":\"senha1234\"}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"ana.costa\",\"senha\":\"errada\"}"))
            .andExpect(status().isUnauthorized());
        var login = mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"ana.costa\",\"senha\":\"senha1234\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.login").value("ana.costa"))
            .andExpect(jsonPath("$.senha").doesNotExist())
            .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(ana.getId().toString()));
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void cadastroPublicoEhProibidoEUsuarioComumNaoAcessaAdministracao() throws Exception {
        mvc.perform(post("/api/auth/cadastro").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Bia\",\"senha\":\"senha1234\"}"))
            .andExpect(status().isUnauthorized());
        Usuario bia = usuarioService.cadastrar("Bia Souza", "senha1234");
        var login = mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"bia.souza\",\"senha\":\"senha1234\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.permissao").value("USUARIO_PADRAO"))
            .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/api/usuarios").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/reservas/usuario/{id}", UUID.randomUUID()).session(session))
            .andExpect(status().isForbidden());
        assertFalse(bia.estaAtivoComoAdmin());
    }

    @Test
    void administradorEntraComLoginEAcessaRotaAdministrativa() throws Exception {
        Usuario admin = usuarioService.cadastrar("Administrador", "senha-admin-123");
        admin.setPerfilAdministrador(new PerfilAdministrador(admin, LocalDate.now()));
        usuarios.saveAndFlush(admin);
        var login = mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"administrador\",\"senha\":\"senha-admin-123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.permissao").value("ADMINISTRADOR"))
            .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/api/usuarios").session(session)).andExpect(status().isOk());
    }
}
