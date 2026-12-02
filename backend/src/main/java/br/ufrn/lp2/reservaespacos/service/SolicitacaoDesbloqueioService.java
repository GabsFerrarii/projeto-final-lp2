package br.ufrn.lp2.reservaespacos.service;

import br.ufrn.lp2.reservaespacos.domain.Bloqueio;
import br.ufrn.lp2.reservaespacos.domain.SituacaoSolicitacao;
import br.ufrn.lp2.reservaespacos.domain.SolicitacaoDesbloqueio;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.repository.BloqueioRepository;
import br.ufrn.lp2.reservaespacos.repository.SolicitacaoDesbloqueioRepository;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitacaoDesbloqueioService {
    private final SolicitacaoDesbloqueioRepository solicitacoes;
    private final BloqueioRepository bloqueios;
    private final UsuarioRepository usuarios;

    public SolicitacaoDesbloqueioService(SolicitacaoDesbloqueioRepository solicitacoes,
                                        BloqueioRepository bloqueios, UsuarioRepository usuarios) {
        this.solicitacoes = solicitacoes;
        this.bloqueios = bloqueios;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public SolicitacaoDesbloqueio buscar(UUID id) {
        return solicitacoes.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao nao encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoDesbloqueio> listarPendentes() {
        return solicitacoes.findBySituacao(SituacaoSolicitacao.PENDENTE);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoDesbloqueio> listarPorUsuario(UUID usuarioId) {
        return solicitacoes.findByBloqueioUsuarioId(usuarioId);
    }

    @Transactional
    public SolicitacaoDesbloqueio solicitar(UUID usuarioId, UUID bloqueioId, String justificativa) {
        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + usuarioId));
        Bloqueio bloqueio = bloqueios.findById(bloqueioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Bloqueio nao encontrado: " + bloqueioId));
        if (!bloqueio.estaVigente() || solicitacoes.findByBloqueioId(bloqueioId).isPresent()) {
            throw new OperacaoNaoPermitidaException("Bloqueio nao admite nova contestacao");
        }
        SolicitacaoDesbloqueio solicitacao = usuario.contestarBloqueio(bloqueio, justificativa);
        bloqueios.save(bloqueio);
        return solicitacoes.save(solicitacao);
    }

    @Transactional
    public SolicitacaoDesbloqueio avaliar(UUID solicitacaoId, UUID administradorId,
                                          boolean acatar, String parecer) {
        return avaliar(solicitacaoId, administradorId, acatar, parecer, null);
    }

    @Transactional
    public SolicitacaoDesbloqueio avaliar(UUID solicitacaoId, UUID administradorId,
                                          boolean acatar, String parecer, Integer diasPenalidade) {
        if (!acatar && diasPenalidade != null && diasPenalidade <= 0) {
            throw new IllegalArgumentException("Prazo de penalidade deve ser maior que zero");
        }
        SolicitacaoDesbloqueio solicitacao = buscar(solicitacaoId);
        if (solicitacao.getSituacao() != SituacaoSolicitacao.PENDENTE) {
            throw new OperacaoNaoPermitidaException("Solicitacao ja avaliada");
        }
        Usuario administrador = usuarios.findById(administradorId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado: " + administradorId));
        if (!administrador.estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Administrador ativo e obrigatorio");
        }
        administrador.getPerfilAdministrador()
            .avaliarDesbloqueio(solicitacao, acatar, parecer, diasPenalidade);
        bloqueios.save(solicitacao.getBloqueio());
        return solicitacoes.save(solicitacao);
    }
}
