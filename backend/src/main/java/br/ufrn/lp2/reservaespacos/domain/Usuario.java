package br.ufrn.lp2.reservaespacos.domain;

import br.ufrn.lp2.reservaespacos.exception.UsuarioBloqueadoException;
import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Entity
public class Usuario {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String senha;

    // Permanece opcional para contas anteriores à adoção do login textual.
    @Column(unique = true)
    private String login;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Vinculo> vinculos = new ArrayList<>();

    @OneToMany(mappedBy = "solicitante", cascade = CascadeType.ALL)
    private List<Reserva> reservas = new ArrayList<>();

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private PerfilAdministrador perfilAdministrador;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<Bloqueio> bloqueios = new ArrayList<>();

    protected Usuario() {
    }

    public Usuario(String nome, String senha) {
        this.nome = nome;
        this.senha = senha;
    }

    public Usuario(String nome, String login, String senha) {
        this(nome, senha);
        this.login = login;
    }

    public boolean estaAtivoComoAdmin() {
        return perfilAdministrador != null && perfilAdministrador.estaAtivo();
    }

    public boolean estaBloqueado() {
        return bloqueios.stream().anyMatch(Bloqueio::estaVigente);
    }

    public Reserva solicitarReserva(Espaco espaco) {
        if (espaco == null) {
            throw new IllegalArgumentException("Espaco nao pode ser nulo");
        }
        if (estaBloqueado()) {
            throw new UsuarioBloqueadoException("Usuário bloqueado não pode efetuar reservas");
        }
        if (!espaco.podeSerReservadoPor(this)) {
            throw new OperacaoNaoPermitidaException("Usuário não pode reservar este espaço");
        }
        Reserva reserva = new Reserva(this, espaco);
        reservas.add(reserva);
        return reserva;
    }

    public Optional<Bloqueio> cancelarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("Reserva nao pode ser nula");
        }
        return reserva.cancelar(this);
    }

    public SolicitacaoDesbloqueio contestarBloqueio(Bloqueio bloqueio, String justificativa) {
        if (bloqueio == null || !this.equals(bloqueio.getUsuario())) {
            throw new IllegalArgumentException("Bloqueio nao pertence ao usuario");
        }
        return bloqueio.contestar(justificativa);
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public String getLogin() {
        return login;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<Vinculo> getVinculos() {
        return vinculos;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public PerfilAdministrador getPerfilAdministrador() {
        return perfilAdministrador;
    }

    public void setPerfilAdministrador(PerfilAdministrador perfilAdministrador) {
        this.perfilAdministrador = perfilAdministrador;
    }

    public List<Bloqueio> getBloqueios() {
        return bloqueios;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
