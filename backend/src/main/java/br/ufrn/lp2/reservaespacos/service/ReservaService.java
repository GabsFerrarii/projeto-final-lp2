package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.PerfilAdministrador;
import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.SituacaoReserva;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.exception.ReservaConflitanteException;
import br.ufrn.lp2.reservaespacos.exception.UsuarioBloqueadoException;
import br.ufrn.lp2.reservaespacos.repository.BloqueioRepository;
import br.ufrn.lp2.reservaespacos.repository.EspacoRepository;
import br.ufrn.lp2.reservaespacos.repository.ReservaRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {
    private final ReservaRepository reservas;
    private final UsuarioRepository usuarios;
    private final EspacoRepository espacos;
    private final BloqueioRepository bloqueios;

    public ReservaService(ReservaRepository reservas, UsuarioRepository usuarios,
            EspacoRepository espacos, BloqueioRepository bloqueios) {
        this.reservas = reservas;
        this.usuarios = usuarios;
        this.espacos = espacos;
        this.bloqueios = bloqueios;
    }

    @Transactional(readOnly = true)
    public Reserva buscar(UUID id) {
        return reservas.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva nao encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(UUID usuarioId) {
        return reservas.findBySolicitanteId(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarPorEspaco(UUID espacoId) {
        return reservas.findByEspacoId(espacoId);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarEmAnalise() {
        return reservas.findBySituacao(SituacaoReserva.EM_ANALISE);
    }

    @Transactional
    public Reserva solicitar(UUID usuarioId, UUID espacoId, LocalDateTime inicio,
            LocalDateTime fim, int qtdPessoas) {
        validarPeriodo(inicio, fim);
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId));
        Espaco espaco = espacos.findById(espacoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Espaço não encontrado: " + espacoId));
        validarCapacidade(espaco, qtdPessoas);
        if (usuario.estaBloqueado()) {
            throw new UsuarioBloqueadoException("Usuário bloqueado não pode efetuar reservas");
        }
        if (!espaco.podeSerReservadoPor(usuario)) {
            throw new OperacaoNaoPermitidaException("Usuário não pode reservar este espaço");
        }
        verificarConflitoAtivo(espacoId, inicio, fim);

        Reserva reserva = usuario.solicitarReserva(espaco);
        reserva.setInicioReserva(inicio);
        reserva.setFimReserva(fim);
        reserva.setQtdPessoas(qtdPessoas);
        return reservas.save(reserva);
    }

    @Transactional
    public Reserva aprovar(UUID reservaId, UUID administradorId) {
        Reserva reserva = buscar(reservaId);
        exigirEmAnalise(reserva);
        PerfilAdministrador admin = buscarAdministrador(administradorId);
        verificarConflitoAtivo(reserva.getEspaco().getId(),
                reserva.getInicioReserva(), reserva.getFimReserva());
        admin.aprovarSolicitacao(reserva);
        return reservas.save(reserva);
    }

    @Transactional
    public Reserva rejeitar(UUID reservaId, UUID administradorId, String motivo) {
        Reserva reserva = buscar(reservaId);
        exigirEmAnalise(reserva);
        buscarAdministrador(administradorId).negarSolicitacao(reserva, motivo);
        return reservas.save(reserva);
    }

    @Transactional
    public Reserva cancelar(UUID reservaId, UUID usuarioId) {
        Reserva reserva = buscar(reservaId);
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + usuarioId));
        Optional<Bloqueio> bloqueio = usuario.cancelarReserva(reserva);
        bloqueio.ifPresent(bloqueios::save);
        return reservas.save(reserva);
    }

    @Transactional
    public Reserva concluir(UUID reservaId) {
        Reserva reserva = buscar(reservaId);
        exigirAtiva(reserva);
        reserva.concluir();
        return reservas.save(reserva);
    }

    @Scheduled(fixedDelayString = "${reserva.encerramento.intervalo-ms:60000}", initialDelayString = "${reserva.encerramento.atraso-inicial-ms:60000}")
    @Transactional
    public void concluirReservasFinalizadas() {
        List<Reserva> finalizadas = reservas.findBySituacaoAndFimReservaLessThanEqual(
                SituacaoReserva.ATIVA,
                LocalDateTime.now());
        for (Reserva reserva : finalizadas) {
            reserva.concluir();
        }
        reservas.saveAll(finalizadas);
    }

    private PerfilAdministrador buscarAdministrador(UUID usuarioId) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + usuarioId));
        if (!usuario.estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Administrador ativo e obrigatorio");
        }
        return usuario.getPerfilAdministrador();
    }

    private void exigirEmAnalise(Reserva reserva) {
        if (reserva.getSituacao() != SituacaoReserva.EM_ANALISE) {
            throw new OperacaoNaoPermitidaException("A reserva nao esta em analise");
        }
    }

    private void exigirAtiva(Reserva reserva) {
        if (reserva.getSituacao() != SituacaoReserva.ATIVA) {
            throw new OperacaoNaoPermitidaException("Apenas reservas ativas podem ser concluidas");
        }
    }

    private void validarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) {
            throw new IllegalArgumentException("Periodo de reserva invalido");
        }
    }

    private void validarCapacidade(Espaco espaco, int qtdPessoas) {
        if (qtdPessoas <= 0 || qtdPessoas > espaco.getCapacidade()) {
            throw new IllegalArgumentException("Quantidade de pessoas excede a capacidade do espaco");
        }
    }

    private void verificarConflitoAtivo(UUID espacoId, LocalDateTime inicio, LocalDateTime fim) {
        if (!reservas.findConflitosHorario(espacoId, List.of(SituacaoReserva.ATIVA), inicio, fim).isEmpty()) {
            throw new ReservaConflitanteException("Espaco ja reservado neste horario");
        }
    }
}
