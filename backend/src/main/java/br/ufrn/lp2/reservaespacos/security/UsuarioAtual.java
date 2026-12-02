package br.ufrn.lp2.reservaespacos.security;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UsuarioAtual {
    private final UsuarioRepository usuarios;

    public UsuarioAtual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public Usuario obter() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new OperacaoNaoPermitidaException("Autenticacao necessaria");
        }
        return usuarios.findByLogin(auth.getName())
            .orElseThrow(() -> new OperacaoNaoPermitidaException("Sessao invalida"));
    }

    public UUID id() {
        return obter().getId();
    }

    public void exigirProprioOuAdmin(UUID id) {
        Usuario usuario = obter();
        if (!usuario.getId().equals(id) && !usuario.estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Acesso negado a dados de outro usuario");
        }
    }

    public void exigirAdmin() {
        if (!obter().estaAtivoComoAdmin()) {
            throw new OperacaoNaoPermitidaException("Administrador ativo e obrigatorio");
        }
    }
}
