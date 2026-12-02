package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:usuario-login-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
class UsuarioLoginTests {
    @Autowired UsuarioService service;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    @Test
    void geraLoginComAcentosPreposicoesHifensENomeUnico() {
        assertEquals("sergio.santos", service.cadastrar("Sérgio Victor dos Santos", "senha1234").getLogin());
        assertEquals("ana.avila", service.cadastrar("Ana-Maria de Ávila", "senha1234").getLogin());
        assertEquals("joao", service.cadastrar("João!", "senha1234").getLogin());
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("!!!", "senha1234"));
    }

    @Test
    void resolveColisoesMantemLoginAposEdicaoEPreservaVinculos() {
        Usuario primeiro = service.cadastrar("Gabriel Ferreira", "senha1234");
        Usuario segundo = service.cadastrar("Gabriel Ferreira", "senha1234");
        Usuario terceiro = service.cadastrar("Gabriel Ferreira", "senha1234");
        assertEquals("gabriel.ferreira", primeiro.getLogin());
        assertEquals("gabriel.ferreira2", segundo.getLogin());
        assertEquals("gabriel.ferreira3", terceiro.getLogin());
        service.atualizarNome(primeiro.getId(), "Gabriel Santos");
        service.cadastrarVinculoAluno(primeiro.getId(), "20260001", LocalDate.now());
        assertEquals("gabriel.ferreira", service.buscar(primeiro.getId()).getLogin());
        assertEquals(1, service.listarVinculos(primeiro.getId()).size());
        assertThrows(DataIntegrityViolationException.class, () -> usuarios.saveAndFlush(
            new Usuario("Outro", "gabriel.ferreira", encoder.encode("senha1234"))));
    }

    @Test
    void naoAlteraContaLegadaSemLogin() {
        Usuario legado = usuarios.saveAndFlush(new Usuario("Conta Legada", encoder.encode("senha1234")));
        service.cadastrar("Conta Nova", "senha1234");
        assertNull(usuarios.findById(legado.getId()).orElseThrow().getLogin());
    }

    @Test
    void cadastrosConcorrentesRecebemLoginsDistintos() throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var iniciar = new CountDownLatch(1);
            var primeiro = executor.submit(() -> { iniciar.await(); return service.cadastrar("Teste Concorrente", "senha1234"); });
            var segundo = executor.submit(() -> { iniciar.await(); return service.cadastrar("Teste Concorrente", "senha1234"); });
            iniciar.countDown();
            assertNotEquals(primeiro.get().getLogin(), segundo.get().getLogin());
        }
    }
}
