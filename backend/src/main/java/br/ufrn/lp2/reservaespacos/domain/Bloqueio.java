package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
public class Bloqueio {

    public static final int DIAS_PENALIDADE_PADRAO = 30;

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToOne(optional = false)
    @JoinColumn(name = "reserva_id", nullable = false, unique = true)
    private Reserva reserva;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    @Column(nullable = false)
    private LocalDateTime dataLiberacao;

    @Column(nullable = false)
    private Integer prazoPenalidadeDias;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusBloqueio status;

    @OneToOne(mappedBy = "bloqueio")
    private SolicitacaoDesbloqueio solicitacao;

    protected Bloqueio() {
    }

    public Bloqueio(Usuario usuario, Reserva reserva) {
        this.usuario = usuario;
        this.reserva = reserva;
        this.dataCriacao = LocalDateTime.now();
        this.prazoPenalidadeDias = DIAS_PENALIDADE_PADRAO;
        this.dataLiberacao = dataCriacao.plusDays(prazoPenalidadeDias);
        this.status = StatusBloqueio.BLOQUEADO;
    }

    public boolean estaVigente() {
        if (status == StatusBloqueio.REVOGADO) {
            return false;
        }
        if (status == StatusBloqueio.CUMPRINDO_PENALIDADE) {
            return LocalDateTime.now().isBefore(dataLiberacao);
        }
        return true;
    }

    public SolicitacaoDesbloqueio contestar(String justificativa) {
        if (justificativa == null || justificativa.isBlank()) {
            throw new IllegalArgumentException("Justificativa e obrigatoria para contestar bloqueio");
        }
        SolicitacaoDesbloqueio novaSolicitacao = new SolicitacaoDesbloqueio(this, justificativa);
        this.solicitacao = novaSolicitacao;
        this.status = StatusBloqueio.EM_CONTESTACAO;
        return novaSolicitacao;
    }

    void revogar(PerfilAdministrador admin) {
        if (admin == null) {
            throw new IllegalArgumentException("Administrador e obrigatorio para revogar bloqueio");
        }
        validarAdministrador(admin);
        this.status = StatusBloqueio.REVOGADO;
        this.dataLiberacao = LocalDateTime.now();
    }

    void aplicarPrazoPenalidade(PerfilAdministrador admin) {
        aplicarPrazoPenalidade(admin, DIAS_PENALIDADE_PADRAO);
    }

    void aplicarPrazoPenalidade(PerfilAdministrador admin, Integer dias) {
        validarAdministrador(admin);
        int prazo = dias == null || dias <= 0 ? DIAS_PENALIDADE_PADRAO : dias;
        this.prazoPenalidadeDias = prazo;
        this.dataLiberacao = LocalDateTime.now().plusDays(prazo);
        this.status = StatusBloqueio.CUMPRINDO_PENALIDADE;
    }

    private void validarAdministrador(PerfilAdministrador admin) {
        if (admin == null || !admin.estaAtivo()) {
            throw new IllegalStateException("Apenas administrador ativo pode avaliar bloqueio");
        }
    }

    public UUID getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataLiberacao() {
        return dataLiberacao;
    }

    public Integer getPrazoPenalidadeDias() {
        return prazoPenalidadeDias;
    }

    public StatusBloqueio getStatus() {
        return status;
    }

    public SolicitacaoDesbloqueio getSolicitacao() {
        return solicitacao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bloqueio other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}