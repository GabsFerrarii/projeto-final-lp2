package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.*;
import br.ufrn.lp2.reservaespacos.exception.*;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:service-integration-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=false"
})
@Transactional
class ServiceIntegrationTests {
    @Autowired private UsuarioService usuarios;
    @Autowired private EspacoService espacos;
    @Autowired private ReservaService reservas;
    @Autowired private BloqueioService bloqueios;
    @Autowired private SolicitacaoDesbloqueioService solicitacoes;
    @Autowired private UsuarioRepository usuarioRepository;

    @Test
    void cadastraUsuarioVinculoEEspaco() {
        Usuario usuario = usuarios.cadastrar("Aluno", "senha1234");
        assertFalse(usuarios.possuiVinculoAtivo(usuario.getId()));
        usuarios.cadastrarVinculoAluno(usuario.getId(), "20260001", LocalDate.now());
        assertTrue(usuarios.possuiVinculoAtivo(usuario.getId()));
        assertEquals(1, usuarios.listarVinculos(usuario.getId()).size());
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 1", "IMD", 30, 1, 40));
        assertTrue(espacos.podeSerReservadoPor(sala.getId(), usuarios.buscar(usuario.getId())));
        assertEquals(1, espacos.buscarPorDepartamento("imd").size());
        assertThrows(RecursoNaoEncontradoException.class, () -> espacos.buscar(UUID.randomUUID()));
    }

    @Test
    void reservaValidaCapacidadeConflitoPermissaoETransicao() {
        Usuario aluno = alunoComVinculo("Aluno A", "20260002");
        Usuario administrador = administrador("Admin A");
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 2", "IMD", 20, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().plusDays(7);
        LocalDateTime fim = inicio.plusHours(2);
        assertThrows(IllegalArgumentException.class,
            () -> reservas.solicitar(aluno.getId(), sala.getId(), inicio, fim, 21));
        Reserva reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, fim, 10);
        assertEquals(SituacaoReserva.EM_ANALISE, reserva.getSituacao());
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> reservas.aprovar(reserva.getId(), aluno.getId()));
        reservas.aprovar(reserva.getId(), administrador.getId());
        assertEquals(SituacaoReserva.ATIVA, reservas.buscar(reserva.getId()).getSituacao());
        assertThrows(ReservaConflitanteException.class,
            () -> reservas.solicitar(aluno.getId(), sala.getId(), inicio.plusMinutes(30), fim, 5));
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> reservas.aprovar(reserva.getId(), administrador.getId()));
        reservas.cancelar(reserva.getId(), aluno.getId());
        assertEquals(SituacaoReserva.CANCELADA, reservas.buscar(reserva.getId()).getSituacao());
        assertFalse(bloqueios.estaBloqueado(aluno.getId()));
    }

    @Test
    void bloqueioEContestacaoSeguemMetodosDeDominio() {
        Usuario aluno = alunoComVinculo("Aluno B", "20260003");
        Usuario administrador = administrador("Admin B");
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 3", "IMD", 25, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        Reserva reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);
        reservas.aprovar(reserva.getId(), administrador.getId());
        Bloqueio bloqueio = bloqueios.registrarNaoComparecimento(reserva.getId());
        assertTrue(bloqueios.estaBloqueado(aluno.getId()));
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> reservas.solicitar(aluno.getId(), sala.getId(), inicio.plusDays(1), inicio.plusDays(1).plusHours(1), 5));
        SolicitacaoDesbloqueio solicitacao = solicitacoes.solicitar(aluno.getId(), bloqueio.getId(), "Justificativa");
        assertEquals(1, solicitacoes.listarPendentes().size());
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> solicitacoes.solicitar(aluno.getId(), bloqueio.getId(), "Outra justificativa"));
        solicitacoes.avaliar(solicitacao.getId(), administrador.getId(), true, "Acatada");
        assertEquals(SituacaoSolicitacao.ACATADA, solicitacoes.buscar(solicitacao.getId()).getSituacao());
        assertEquals(StatusBloqueio.REVOGADO, bloqueios.buscar(bloqueio.getId()).getStatus());
        assertFalse(bloqueios.estaBloqueado(aluno.getId()));
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> solicitacoes.avaliar(solicitacao.getId(), administrador.getId(), true, "Novamente"));
    }

    @Test
    void rejeicaoDeReservaExigeEstadoEmAnalise() {
        Usuario aluno = alunoComVinculo("Aluno C", "20260004");
        Usuario administrador = administrador("Admin C");
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 4", "IMD", 25, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().plusDays(3);
        Reserva reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);

        reservas.rejeitar(reserva.getId(), administrador.getId(), "Manutencao");
        assertEquals(SituacaoReserva.RECUSADA, reservas.buscar(reserva.getId()).getSituacao());
        assertEquals("Manutencao", reserva.getMotivoRecusa());
        assertThrows(OperacaoNaoPermitidaException.class,
            () -> reservas.rejeitar(reserva.getId(), administrador.getId(), "Novamente"));
    }

    @Test
    void rejeicaoDeDesbloqueioAplicaPrazoPenalidadeCustomizadoOuPadrao() {
        Usuario aluno1 = alunoComVinculo("Aluno F", "20260007");
        Usuario aluno2 = alunoComVinculo("Aluno G", "20260008");
        Usuario administrador = administrador("Admin F");
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 8", "IMD", 25, 1, 40));

        LocalDateTime inicio = LocalDateTime.now().plusDays(2);
        Reserva r1 = reservas.solicitar(aluno1.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);
        reservas.aprovar(r1.getId(), administrador.getId());
        Bloqueio b1 = bloqueios.registrarNaoComparecimento(r1.getId());
        SolicitacaoDesbloqueio s1 = solicitacoes.solicitar(aluno1.getId(), b1.getId(), "Motivo 1");

        assertThrows(IllegalArgumentException.class,
            () -> solicitacoes.avaliar(s1.getId(), administrador.getId(), false, "Invalido", 0));

        solicitacoes.avaliar(s1.getId(), administrador.getId(), false, "Reincidencia grave", 60);
        Bloqueio b1Atualizado = bloqueios.buscar(b1.getId());
        assertEquals(SituacaoSolicitacao.REJEITADA, solicitacoes.buscar(s1.getId()).getSituacao());
        assertEquals(StatusBloqueio.CUMPRINDO_PENALIDADE, b1Atualizado.getStatus());
        assertEquals(60, b1Atualizado.getPrazoPenalidadeDias());
        assertTrue(b1Atualizado.getDataLiberacao().isAfter(LocalDateTime.now().plusDays(59)));

        Reserva r2 = reservas.solicitar(aluno2.getId(), sala.getId(), inicio.plusDays(1), inicio.plusDays(1).plusHours(1), 5);
        reservas.aprovar(r2.getId(), administrador.getId());
        Bloqueio b2 = bloqueios.registrarNaoComparecimento(r2.getId());
        SolicitacaoDesbloqueio s2 = solicitacoes.solicitar(aluno2.getId(), b2.getId(), "Motivo 2");

        solicitacoes.avaliar(s2.getId(), administrador.getId(), false, "Sem justificativa");
        Bloqueio b2Atualizado = bloqueios.buscar(b2.getId());
        assertEquals(Bloqueio.DIAS_PENALIDADE_PADRAO, b2Atualizado.getPrazoPenalidadeDias());
    }

    @Test
    void concluirReservaAtivaELiberaEspaco() {
        Usuario aluno = alunoComVinculo("Aluno D", "20260005");
        Usuario administrador = administrador("Admin D");
        SalaDeAula sala = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 5", "IMD", 25, 1, 40));
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        Reserva reserva = reservas.solicitar(aluno.getId(), sala.getId(), inicio, inicio.plusHours(1), 5);

        assertThrows(OperacaoNaoPermitidaException.class, () -> reservas.concluir(reserva.getId()));

        reservas.aprovar(reserva.getId(), administrador.getId());
        assertTrue(espacos.buscar(sala.getId()).isReservado());

        Reserva concluida = reservas.concluir(reserva.getId());
        assertEquals(SituacaoReserva.CONCLUIDA, concluida.getSituacao());
        assertFalse(espacos.buscar(sala.getId()).isReservado());
        assertThrows(OperacaoNaoPermitidaException.class, () -> reservas.concluir(reserva.getId()));
        assertThrows(RecursoNaoEncontradoException.class, () -> reservas.concluir(UUID.randomUUID()));
    }

    @Test
    void rotinaAgendadaConcluiApenasReservasAtivasFinalizadas() {
        Usuario aluno = alunoComVinculo("Aluno E", "20260006");
        Usuario administrador = administrador("Admin E");
        SalaDeAula salaFinalizada = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 6", "IMD", 25, 1, 40));
        SalaDeAula salaEmAndamento = (SalaDeAula) espacos.cadastrar(new SalaDeAula("Sala 7", "IMD", 25, 1, 40));

        LocalDateTime agora = LocalDateTime.now();
        Reserva finalizada = reservas.solicitar(
            aluno.getId(), salaFinalizada.getId(), agora.minusHours(3), agora.minusHours(1), 5);
        reservas.aprovar(finalizada.getId(), administrador.getId());

        Reserva emAndamento = reservas.solicitar(
            aluno.getId(), salaEmAndamento.getId(), agora.minusMinutes(10), agora.plusHours(2), 5);
        reservas.aprovar(emAndamento.getId(), administrador.getId());

        Reserva emAnaliseExpirada = reservas.solicitar(
            aluno.getId(), salaEmAndamento.getId(), agora.minusHours(4), agora.minusHours(2), 5);

        reservas.concluirReservasFinalizadas();

        assertEquals(SituacaoReserva.CONCLUIDA, reservas.buscar(finalizada.getId()).getSituacao());
        assertFalse(espacos.buscar(salaFinalizada.getId()).isReservado());

        assertEquals(SituacaoReserva.ATIVA, reservas.buscar(emAndamento.getId()).getSituacao());
        assertTrue(espacos.buscar(salaEmAndamento.getId()).isReservado());

        assertEquals(SituacaoReserva.EM_ANALISE, reservas.buscar(emAnaliseExpirada.getId()).getSituacao());
    }

    private Usuario alunoComVinculo(String nome, String matricula) {
        Usuario aluno = usuarios.cadastrar(nome, "senha1234");
        usuarios.cadastrarVinculoAluno(aluno.getId(), matricula, LocalDate.now());
        return aluno;
    }

    private Usuario administrador(String nome) {
        Usuario administrador = usuarios.cadastrar(nome, "senha1234");
        administrador.setPerfilAdministrador(new PerfilAdministrador(administrador, LocalDate.now()));
        return usuarioRepository.save(administrador);
    }
}
