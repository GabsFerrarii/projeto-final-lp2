package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:domain-alignment-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
class DomainAlignmentTests {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void salaDeAulaAndAuditorioValidateBloqueioAndVinculos() {
        Usuario usuario = new Usuario("Maria", "senha");
        SalaDeAula sala = new SalaDeAula("Sala 101", "DIMAp", 40, 1, 60);
        Auditorio auditorio = new Auditorio("Auditorio A", "CCET", 200, 2, true);

        assertFalse(sala.podeSerReservadoPor(null));
        assertFalse(auditorio.podeSerReservadoPor(null));
        assertFalse(sala.podeSerReservadoPor(usuario));
        assertFalse(auditorio.podeSerReservadoPor(usuario));

        VinculoAluno vinculoInativo = new VinculoAluno(usuario, "2025001", LocalDate.now().minusDays(10));
        vinculoInativo.setAtivo(false);
        usuario.getVinculos().add(vinculoInativo);
        assertFalse(sala.podeSerReservadoPor(usuario));
        assertFalse(auditorio.podeSerReservadoPor(usuario));

        VinculoAluno vinculoAtivo = new VinculoAluno(usuario, "2025002", LocalDate.now().minusDays(1));
        usuario.getVinculos().add(vinculoAtivo);
        assertTrue(sala.podeSerReservadoPor(usuario));
        assertTrue(auditorio.podeSerReservadoPor(usuario));

        Reserva reserva = usuario.solicitarReserva(sala);
        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);
        admin.aprovarSolicitacao(reserva);
        reserva.setInicioReserva(LocalDateTime.now().plusHours(2));

        usuario.cancelarReserva(reserva);
        assertTrue(usuario.estaBloqueado());
        assertFalse(sala.podeSerReservadoPor(usuario));
        assertFalse(auditorio.podeSerReservadoPor(usuario));
    }

    @Test
    void cancelarReservaDelegatesAndLinksBloqueioToUsuario() {
        Usuario aluno = new Usuario("Joao", "123");
        aluno.getVinculos().add(new VinculoAluno(aluno, "2025003", LocalDate.now()));
        SalaDeAula sala = new SalaDeAula("Sala 102", "DIMAp", 30, 1, 50);

        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);

        assertThrows(IllegalArgumentException.class, () -> aluno.cancelarReserva(null));

        Reserva emAnalise = aluno.solicitarReserva(sala);
        emAnalise.setInicioReserva(LocalDateTime.now().plusHours(1));
        Optional<Bloqueio> bloqueioAnalise = aluno.cancelarReserva(emAnalise);
        assertTrue(bloqueioAnalise.isEmpty());
        assertEquals(SituacaoReserva.CANCELADA, emAnalise.getSituacao());
        assertTrue(aluno.getBloqueios().isEmpty());

        Reserva ativaTardia = aluno.solicitarReserva(sala);
        admin.aprovarSolicitacao(ativaTardia);
        ativaTardia.setInicioReserva(LocalDateTime.now().plusHours(4));
        Optional<Bloqueio> bloqueioTardio = aluno.cancelarReserva(ativaTardia);
        assertTrue(bloqueioTardio.isPresent());
        assertEquals(SituacaoReserva.CANCELADA, ativaTardia.getSituacao());
        assertFalse(sala.isReservado());
        assertEquals(1, aluno.getBloqueios().size());
        assertTrue(aluno.getBloqueios().contains(bloqueioTardio.get()));
        assertTrue(aluno.estaBloqueado());

        bloqueioTardio.get().revogar(admin);
        Reserva reservaAdminCancela = aluno.solicitarReserva(sala);
        admin.aprovarSolicitacao(reservaAdminCancela);
        reservaAdminCancela.setInicioReserva(LocalDateTime.now().plusHours(2));
        Optional<Bloqueio> semBloqueioAdmin = adminUser.cancelarReserva(reservaAdminCancela);
        assertTrue(semBloqueioAdmin.isEmpty());
        assertEquals(SituacaoReserva.CANCELADA, reservaAdminCancela.getSituacao());
        assertFalse(sala.isReservado());
    }

    @Test
    void registrarNaoComparecimentoRequiresAtivaAndLinksBloqueio() {
        Usuario professor = new Usuario("Prof", "123");
        professor.getVinculos().add(new VinculoProfessor(professor, "1001", LocalDate.now()));
        SalaDeAula sala = new SalaDeAula("Sala 103", "DIMAp", 35, 1, 55);

        Reserva emAnalise = professor.solicitarReserva(sala);
        assertThrows(IllegalStateException.class, emAnalise::registrarNaoComparecimento);

        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);
        admin.aprovarSolicitacao(emAnalise);

        Bloqueio bloqueio = emAnalise.registrarNaoComparecimento();
        assertEquals(SituacaoReserva.NAO_COMPARECEU, emAnalise.getSituacao());
        assertFalse(sala.isReservado());
        assertEquals(1, professor.getBloqueios().size());
        assertEquals(bloqueio, professor.getBloqueios().get(0));
        assertTrue(professor.estaBloqueado());
    }

    @Test
    void concluirRequiresAtivaAndLiberatesEspaco() {
        Usuario professor = new Usuario("Prof Concluir", "123");
        professor.getVinculos().add(new VinculoProfessor(professor, "1002", LocalDate.now()));
        SalaDeAula sala = new SalaDeAula("Sala 106", "DIMAp", 35, 1, 55);

        Reserva emAnalise = professor.solicitarReserva(sala);
        assertThrows(IllegalStateException.class, emAnalise::concluir);

        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);
        admin.aprovarSolicitacao(emAnalise);
        assertTrue(sala.isReservado());

        emAnalise.concluir();
        assertEquals(SituacaoReserva.CONCLUIDA, emAnalise.getSituacao());
        assertFalse(sala.isReservado());
        assertThrows(IllegalStateException.class, emAnalise::concluir);
    }

    @Test
    void reservaDoesNotExposeSetSituacao() {
        assertThrows(NoSuchMethodException.class,
            () -> Reserva.class.getMethod("setSituacao", SituacaoReserva.class));
    }

    @Test
    void perfilAdministradorNegarSolicitacaoStoresMotivo() {
        Usuario aluno = new Usuario("Ana", "123");
        aluno.getVinculos().add(new VinculoAluno(aluno, "2025004", LocalDate.now()));
        SalaDeAula sala = new SalaDeAula("Sala 104", "DIMAp", 25, 1, 40);
        Reserva reserva = aluno.solicitarReserva(sala);

        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);

        admin.negarSolicitacao(reserva, "Manutencao programada");
        assertEquals(SituacaoReserva.RECUSADA, reserva.getSituacao());
        assertEquals("Manutencao programada", reserva.getMotivoRecusa());
    }

    @Test
    void bloqueioCumprindoPenalidadeExpiresAfterDataLiberacao() throws Exception {
        Usuario aluno = new Usuario("Carlos", "123");
        aluno.getVinculos().add(new VinculoAluno(aluno, "2025005", LocalDate.now()));
        SalaDeAula sala = new SalaDeAula("Sala 105", "DIMAp", 20, 1, 35);
        Reserva reserva = aluno.solicitarReserva(sala);

        Usuario adminUser = new Usuario("Admin", "admin");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);
        admin.aprovarSolicitacao(reserva);

        Bloqueio bloqueio = reserva.registrarNaoComparecimento();
        assertTrue(bloqueio.estaVigente());

        SolicitacaoDesbloqueio solicitacao = aluno.contestarBloqueio(bloqueio, "Atestado medico");
        assertTrue(bloqueio.estaVigente());

        admin.avaliarDesbloqueio(solicitacao, false, "Justificativa insuficiente", 5);
        assertEquals(StatusBloqueio.CUMPRINDO_PENALIDADE, bloqueio.getStatus());
        assertTrue(bloqueio.estaVigente());

        Field dataLiberacaoField = Bloqueio.class.getDeclaredField("dataLiberacao");
        dataLiberacaoField.setAccessible(true);
        dataLiberacaoField.set(bloqueio, LocalDateTime.now().minusMinutes(1));

        assertFalse(bloqueio.estaVigente());
        assertFalse(aluno.estaBloqueado());
    }

    @Test
    void entityEqualsAndHashCodeWorkAcrossTransientAndPersistedH2Instances() {
        Usuario transientA = new Usuario("A", "1");
        Usuario transientB = new Usuario("B", "2");
        assertEquals(transientA, transientA);
        assertNotEquals(transientA, transientB);

        UUID[] ids = transactionTemplate.execute(status -> {
            Usuario usuario = new Usuario("Prof Persisted", "123");
            VinculoProfessor vinculo = new VinculoProfessor(usuario, "9999", LocalDate.now());
            usuario.getVinculos().add(vinculo);

            Laboratorio lab = new Laboratorio("Lab Redes", "DIMAp", 25, 1);
            vinculo.getLaboratorios().add(lab);

            entityManager.persist(lab);
            entityManager.persist(usuario);

            Reserva reserva = usuario.solicitarReserva(lab);
            usuario.getReservas().add(reserva);
            entityManager.flush();

            return new UUID[] { usuario.getId(), lab.getId(), reserva.getId(), vinculo.getId() };
        });

        Usuario usuarioDetached = transactionTemplate.execute(status -> {
            Usuario usuario = entityManager.find(Usuario.class, ids[0]);
            usuario.getVinculos().size();
            usuario.getBloqueios().size();
            return usuario;
        });

        VinculoProfessor vinculoDetached = transactionTemplate.execute(status -> {
            VinculoProfessor vinculo = entityManager.find(VinculoProfessor.class, ids[3]);
            vinculo.getLaboratorios().size();
            return vinculo;
        });

        transactionTemplate.executeWithoutResult(status -> {
            Usuario outraInstanciaUsuario = entityManager.find(Usuario.class, ids[0]);
            outraInstanciaUsuario.getVinculos().size();
            outraInstanciaUsuario.getBloqueios().size();
            Laboratorio outraInstanciaLab = entityManager.find(Laboratorio.class, ids[1]);
            Reserva reservaRecarregada = entityManager.find(Reserva.class, ids[2]);

            assertNotSame(usuarioDetached, reservaRecarregada.getSolicitante());
            assertEquals(usuarioDetached, reservaRecarregada.getSolicitante());
            assertEquals(usuarioDetached.hashCode(), reservaRecarregada.getSolicitante().hashCode());
            assertNotSame(vinculoDetached.getLaboratorios().get(0), outraInstanciaLab);
            assertTrue(vinculoDetached.getLaboratorios().contains(outraInstanciaLab));
            assertTrue(outraInstanciaLab.podeSerReservadoPor(outraInstanciaUsuario));
            assertTrue(usuarioDetached.cancelarReserva(reservaRecarregada).isEmpty());
        });
    }
}
