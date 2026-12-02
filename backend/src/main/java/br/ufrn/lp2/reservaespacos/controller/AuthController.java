package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.security.UsuarioAtual;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UsuarioAtual atual;
    private final HttpSessionSecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager, UsuarioAtual atual) {
        this.authenticationManager = authenticationManager;
        this.atual = atual;
    }

    public record LoginRequest(String login, String senha) {}
    public record UsuarioResponse(UUID id, String nome, String login, String permissao) {
        static UsuarioResponse from(Usuario usuario) {
            return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getLogin(),
                usuario.estaAtivoComoAdmin() ? "ADMINISTRADOR" : "USUARIO_PADRAO");
        }
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PostMapping("/login")
    public UsuarioResponse login(@RequestBody LoginRequest request,
                                 HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        if (request == null || request.login() == null || request.login().isBlank() || request.senha() == null) {
            throw new IllegalArgumentException("Login e senha sao obrigatorios");
        }
        try {
            var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login().trim().toLowerCase(java.util.Locale.ROOT), request.senha()));
            servletRequest.getSession(true);
            servletRequest.changeSessionId();
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            contextRepository.saveContext(context, servletRequest, servletResponse);
            return UsuarioResponse.from(atual.obter());
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new BadCredentialsException("Credenciais invalidas");
        }
    }

    @GetMapping("/me")
    public UsuarioResponse me() {
        return UsuarioResponse.from(atual.obter());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
}
