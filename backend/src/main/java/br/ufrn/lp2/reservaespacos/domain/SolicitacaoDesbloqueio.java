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
public class SolicitacaoDesbloqueio {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "bloqueio_id", nullable = false, unique = true)
    private Bloqueio bloqueio;

    @Column(nullable = false)
    private String justificativa;

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoSolicitacao situacao;

    @ManyToOne
    @JoinColumn(name = "avaliador_id")
    private PerfilAdministrador avaliador;

    private String parecerAdmin;

    private LocalDateTime dataAvaliacao;

    protected SolicitacaoDesbloqueio() {
    }

    public SolicitacaoDesbloqueio(Bloqueio bloqueio, String justificativa) {
        this.bloqueio = bloqueio;
        this.justificativa = justificativa;
        this.dataSolicitacao = LocalDateTime.now();
        this.situacao = SituacaoSolicitacao.PENDENTE;
    }

    void acatar(PerfilAdministrador admin, String parecer) {
        validarAdministrador(admin);
        this.situacao = SituacaoSolicitacao.ACATADA;
        this.avaliador = admin;
        this.parecerAdmin = parecer;
        this.dataAvaliacao = LocalDateTime.now();
        this.bloqueio.revogar(admin);
    }

    void rejeitar(PerfilAdministrador admin, String parecer) {
        rejeitar(admin, parecer, null);
    }

    void rejeitar(PerfilAdministrador admin, String parecer, Integer diasPenalidade) {
        validarAdministrador(admin);
        validarParecerObrigatorio(parecer);
        this.situacao = SituacaoSolicitacao.REJEITADA;
        this.avaliador = admin;
        this.parecerAdmin = parecer;
        this.dataAvaliacao = LocalDateTime.now();
        if (diasPenalidade == null) {
            this.bloqueio.aplicarPrazoPenalidade(admin);
            return;
        }
        this.bloqueio.aplicarPrazoPenalidade(admin, diasPenalidade);
    }

    private void validarAdministrador(PerfilAdministrador admin) {
        if (admin == null) {
            throw new IllegalArgumentException("Administrador e obrigatorio para avaliar solicitacao");
        }
        if (!admin.estaAtivo()) {
            throw new IllegalStateException("Apenas administrador ativo pode avaliar solicitacao");
        }
    }

    private void validarParecerObrigatorio(String parecer) {
        if (parecer == null || parecer.isBlank()) {
            throw new IllegalArgumentException("Parecer do administrador e obrigatorio para rejeitar solicitacao");
        }
    }

    public UUID getId() {
        return id;
    }

    public Bloqueio getBloqueio() {
        return bloqueio;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public SituacaoSolicitacao getSituacao() {
        return situacao;
    }

    public PerfilAdministrador getAvaliador() {
        return avaliador;
    }

    public String getParecerAdmin() {
        return parecerAdmin;
    }

    public LocalDateTime getDataAvaliacao() {
        return dataAvaliacao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SolicitacaoDesbloqueio other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}