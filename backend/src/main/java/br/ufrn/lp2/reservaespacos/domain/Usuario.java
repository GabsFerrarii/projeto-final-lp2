package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
        if (!espaco.podeSerReservadoPor(this)) {
            throw new IllegalStateException("Usuario nao pode reservar este espaco");
        }
        Reserva reserva = new Reserva(this, espaco);
        reservas.add(reserva);
        return reserva;
    }

    public Optional<Bloqueio> cancelarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("Reserva nao pode ser nula");
        }
        LocalDateTime limiteCancelamento = reserva.getInicioReserva().minusDays(1);
        if (LocalDateTime.now().isAfter(limiteCancelamento)) {
            throw new IllegalStateException("Cancelamento permitido somente ate 1 dia antes do inicio da reserva");
        }

        Optional<Bloqueio> bloqueio = reserva.cancelar(this);
        reserva.setSituacao(SituacaoReserva.CANCELADA);
        return bloqueio;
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
}