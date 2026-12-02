package br.ufrn.lp2.reservaespacos.repository;

import br.ufrn.lp2.reservaespacos.domain.Auditorio;
import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.SituacaoReserva;
import br.ufrn.lp2.reservaespacos.domain.SituacaoSolicitacao;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import br.ufrn.lp2.reservaespacos.domain.StatusBloqueio;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.domain.VinculoAluno;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:repository-integration-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class RepositoryIntegrationTests {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EspacoRepository espacoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @Autowired
    private SolicitacaoDesbloqueioRepository solicitacaoDesbloqueioRepository;

    @Test
    void queriesAcrossAllRepositoriesWorkWithH2() {
        Usuario adminUser = new Usuario("Admin Principal", "admin123");
        PerfilAdministrador admin = new PerfilAdministrador(adminUser, LocalDate.now());
        adminUser.setPerfilAdministrador(admin);
        usuarioRepository.save(adminUser);

        Usuario aluno = new Usuario("Joao Silva", "senha123");
        aluno.getVinculos().add(new VinculoAluno(aluno, "20260001", LocalDate.now()));
        usuarioRepository.save(aluno);

        assertTrue(usuarioRepository.findByNome("Joao Silva").isPresent());
        assertEquals(1, usuarioRepository.findByNomeContainingIgnoreCase("joao").size());
        assertEquals(1, usuarioRepository.findByPerfilAdministradorAtivoTrue().size());

        SalaDeAula sala = espacoRepository.save(new SalaDeAula("Sala B1", "DIMAp", 40, 1, 55));
        Auditorio auditorio = espacoRepository.save(new Auditorio("Auditorio Central", "CCET", 200, 2, true));

        assertEquals(1, espacoRepository.findByDepartamentoIgnoreCase("dimap").size());
        assertEquals(1, espacoRepository.findByNomeContainingIgnoreCase("auditorio").size());
        assertEquals(2, espacoRepository.findByReservadoFalse().size());
        assertEquals(1, espacoRepository.findByCapacidadeGreaterThanEqual(100).size());

        LocalDateTime inicio = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime fim = inicio.plusHours(2);

        Reserva reserva = aluno.solicitarReserva(sala);
        reserva.setInicioReserva(inicio);
        reserva.setFimReserva(fim);
        admin.aprovarSolicitacao(reserva);
        reservaRepository.save(reserva);
        espacoRepository.save(sala);

        assertEquals(1, espacoRepository.findByReservadoFalse().size());
        assertEquals(auditorio, espacoRepository.findByReservadoFalse().get(0));
        assertEquals(1, reservaRepository.findBySolicitanteId(aluno.getId()).size());
        assertEquals(1, reservaRepository.findByEspacoId(sala.getId()).size());
        assertEquals(1, reservaRepository.findBySituacao(SituacaoReserva.ATIVA).size());
        assertEquals(1, reservaRepository.findBySolicitanteIdAndSituacao(aluno.getId(), SituacaoReserva.ATIVA).size());
        assertEquals(1, reservaRepository.findConflitosHorario(
            sala.getId(),
            List.of(SituacaoReserva.EM_ANALISE, SituacaoReserva.ATIVA),
            inicio.plusMinutes(30),
            fim.plusMinutes(30)
        ).size());
        assertTrue(reservaRepository.findConflitosHorario(
            sala.getId(),
            List.of(SituacaoReserva.EM_ANALISE, SituacaoReserva.ATIVA),
            fim,
            fim.plusHours(1)
        ).isEmpty());

        Bloqueio bloqueio = reserva.registrarNaoComparecimento();
        bloqueioRepository.save(bloqueio);
        reservaRepository.save(reserva);

        assertEquals(1, bloqueioRepository.findByUsuarioId(aluno.getId()).size());
        assertEquals(1, bloqueioRepository.findByStatus(StatusBloqueio.BLOQUEADO).size());
        assertEquals(1, bloqueioRepository.findByUsuarioIdAndStatus(aluno.getId(), StatusBloqueio.BLOQUEADO).size());
        assertTrue(bloqueioRepository.findByReservaId(reserva.getId()).isPresent());

        SolicitacaoDesbloqueio solicitacao = aluno.contestarBloqueio(bloqueio, "Problema de saude");
        solicitacaoDesbloqueioRepository.save(solicitacao);
        bloqueioRepository.save(bloqueio);

        assertEquals(1, solicitacaoDesbloqueioRepository.findBySituacao(SituacaoSolicitacao.PENDENTE).size());
        assertTrue(solicitacaoDesbloqueioRepository.findByBloqueioId(bloqueio.getId()).isPresent());
        assertEquals(1, solicitacaoDesbloqueioRepository.findByBloqueioUsuarioId(aluno.getId()).size());

        admin.avaliarDesbloqueio(solicitacao, true, "Atestado validado");
        solicitacaoDesbloqueioRepository.save(solicitacao);

        assertEquals(1, solicitacaoDesbloqueioRepository.findByAvaliadorId(admin.getId()).size());
        assertEquals(1, solicitacaoDesbloqueioRepository.findBySituacao(SituacaoSolicitacao.ACATADA).size());
    }
}

