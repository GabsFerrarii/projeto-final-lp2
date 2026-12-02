package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Entity
public class Reserva {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "espaco_id", nullable = false)
    private Espaco espaco;

    @Column(nullable = false)
    private LocalDateTime inicioReserva;

    @Column(nullable = false)
    private LocalDateTime fimReserva;

    @Column(nullable = false)
    private Integer qtdPessoas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoReserva situacao;

    private String motivoRecusa;

    protected Reserva() {
    }

    public Reserva(Usuario solicitante, Espaco espaco) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Solicitante nao pode ser nulo");
        }
        if (espaco == null) {
            throw new IllegalArgumentException("Espaco nao pode ser nulo");
        }
        if (!espaco.podeSerReservadoPor(solicitante)) {
            throw new IllegalStateException("Solicitante nao pode reservar este espaco");
        }
        this.solicitante = solicitante;
        this.espaco = espaco;
        this.inicioReserva = LocalDateTime.now();
        this.fimReserva = LocalDateTime.now().plusHours(1);
        this.qtdPessoas = 1;
        this.situacao = SituacaoReserva.EM_ANALISE;
    }

    void aprovar(PerfilAdministrador admin) {
        validarAdministrador(admin);
        this.situacao = SituacaoReserva.ATIVA;
        this.motivoRecusa = null;
        this.espaco.reservarEspaco();
    }

    void recusar(PerfilAdministrador admin, String motivo) {
        validarAdministrador(admin);
        this.situacao = SituacaoReserva.RECUSADA;
        this.motivoRecusa = motivo;
    }

    void recusar(PerfilAdministrador admin) {
        recusar(admin, null);
    }

    public Optional<Bloqueio> cancelar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario nao pode ser nulo");
        }
        boolean permitido = usuario.equals(solicitante) || usuario.estaAtivoComoAdmin();
        if (!permitido) {
            throw new IllegalStateException("Usuario nao autorizado a cancelar esta reserva");
        }

        if (situacao == SituacaoReserva.EM_ANALISE) {
            this.situacao = SituacaoReserva.CANCELADA;
            return Optional.empty();
        }

        if (situacao == SituacaoReserva.ATIVA) {
            this.situacao = SituacaoReserva.CANCELADA;
            this.espaco.liberarEspaco();
            LocalDateTime limiteSemPenalidade = inicioReserva.minusDays(1);
            if (usuario.equals(solicitante) && LocalDateTime.now().isAfter(limiteSemPenalidade)) {
                Bloqueio bloqueio = new Bloqueio(this.solicitante, this);
                this.solicitante.getBloqueios().add(bloqueio);
                return Optional.of(bloqueio);
            }
            return Optional.empty();
        }

        throw new IllegalStateException("Reserva nao pode ser cancelada no estado atual");
    }

    public void concluir() {
        if (this.situacao != SituacaoReserva.ATIVA) {
            throw new IllegalStateException("Apenas reservas ativas podem ser concluidas");
        }
        this.situacao = SituacaoReserva.CONCLUIDA;
        this.espaco.liberarEspaco();
    }

    public Bloqueio registrarNaoComparecimento() {
        if (this.situacao != SituacaoReserva.ATIVA) {
            throw new IllegalStateException("Apenas reservas ativas podem registrar nao comparecimento");
        }
        this.situacao = SituacaoReserva.NAO_COMPARECEU;
        this.espaco.liberarEspaco();
        Bloqueio bloqueio = new Bloqueio(this.solicitante, this);
        this.solicitante.getBloqueios().add(bloqueio);
        return bloqueio;
    }

    private void validarAdministrador(PerfilAdministrador admin) {
        if (admin == null || !admin.estaAtivo()) {
            throw new IllegalStateException("Apenas administrador ativo pode avaliar reservas");
        }
    }

    public UUID getId() {
        return id;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public Espaco getEspaco() {
        return espaco;
    }

    public LocalDateTime getInicioReserva() {
        return inicioReserva;
    }

    public void setInicioReserva(LocalDateTime inicioReserva) {
        this.inicioReserva = inicioReserva;
    }

    public LocalDateTime getFimReserva() {
        return fimReserva;
    }

    public void setFimReserva(LocalDateTime fimReserva) {
        this.fimReserva = fimReserva;
    }

    public Integer getQtdPessoas() {
        return qtdPessoas;
    }

    public void setQtdPessoas(Integer qtdPessoas) {
        this.qtdPessoas = qtdPessoas;
    }

    public SituacaoReserva getSituacao() {
        return situacao;
    }

    public String getMotivoRecusa() {
        return motivoRecusa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reserva other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}