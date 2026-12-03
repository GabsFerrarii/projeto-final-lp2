package br.ufrn.lp2.reservaespacos.security;

import br.ufrn.lp2.reservaespacos.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment) throws Exception {
        boolean dev = java.util.Arrays.asList(environment.getActiveProfiles()).contains("dev");
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers(dev ? new String[]{"/h2-console/**"} : new String[]{}))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/api/auth/csrf", "/api/auth/login").permitAll()
                .requestMatchers("/h2-console/**").access((authentication, context) ->
                    new org.springframework.security.authorization.AuthorizationDecision(dev))
                .requestMatchers(HttpMethod.GET, "/api/usuarios").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/usuarios/*/administrador", "/api/usuarios/*/vinculos/professor", "/api/usuarios/*/vinculos/professor/**", "/api/bolsas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/bolsas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/espacos", "/api/bloqueios/nao-comparecimento").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/espacos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/espacos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/reservas/em-analise", "/api/reservas/espaco/**", "/api/solicitacoes-desbloqueio/pendentes").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/reservas/*/aprovar", "/api/reservas/*/rejeitar", "/api/reservas/*/concluir", "/api/solicitacoes-desbloqueio/*/avaliar").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, exception) -> response.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                .accessDeniedHandler((request, response, exception) -> response.sendError(HttpServletResponse.SC_FORBIDDEN)))
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable());
        if (dev) http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return login -> {
            var usuario = usuarios.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais invalidas"));
            return new User(usuario.getLogin(), usuario.getSenha(),
                java.util.List.of(new SimpleGrantedAuthority(
                    usuario.estaAtivoComoAdmin() ? "ROLE_ADMIN" : "ROLE_USUARIO")));
        };
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }
}
