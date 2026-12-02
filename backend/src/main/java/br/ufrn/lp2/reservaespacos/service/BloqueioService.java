package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.Reserva;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.BloqueioRepository;
import br.ufrn.lp2.reservaespacos.repository.ReservaRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BloqueioService {
    private final BloqueioRepository bloqueios;
    private final ReservaRepository reservas;
    private final UsuarioRepository usuarios;

    public BloqueioService(BloqueioRepository bloqueios, ReservaRepository reservas, UsuarioRepository usuarios) {
        this.bloqueios = bloqueios;
        this.reservas = reservas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public Bloqueio buscar(UUID id) {
        return bloqueios.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Bloqueio nao encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<Bloqueio> listarPorUsuario(UUID usuarioId) {
        return bloqueios.findByUsuarioId(usuarioId);
    }

    @Transactional(readOnly = true)
    public boolean estaBloqueado(UUID usuarioId) {
        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + usuarioId));
        return usuario.estaBloqueado();
    }

    @Transactional
    public Bloqueio registrarNaoComparecimento(UUID reservaId) {
        Reserva reserva = reservas.findById(reservaId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva nao encontrada: " + reservaId));
        Bloqueio bloqueio = reserva.registrarNaoComparecimento();
        reservas.save(reserva);
        return bloqueios.save(bloqueio);
    }
}
