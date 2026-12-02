package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
public class PerfilAdministrador {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate dataNomeacao;

    @Column(nullable = false)
    private boolean ativo;

    private LocalDate dataRevogacao;

    @OneToMany(mappedBy = "avaliador")
    private List<SolicitacaoDesbloqueio> solicitacoesAvaliadas = new ArrayList<>();

    protected PerfilAdministrador() {
    }

    public PerfilAdministrador(Usuario usuario, LocalDate dataNomeacao) {
        this.usuario = usuario;
        this.dataNomeacao = dataNomeacao;
        this.ativo = true;
    }

    public boolean estaAtivo() {
        if (!ativo) {
            return false;
        }
        return dataRevogacao == null || dataRevogacao.isAfter(LocalDate.now());
    }

    public void aprovarSolicitacao(Reserva reserva) {
        reserva.aprovar(this);
    }

    public void negarSolicitacao(Reserva reserva, String motivo) {
        reserva.recusar(this, motivo);
    }

    public void avaliarDesbloqueio(SolicitacaoDesbloqueio solicitacao, boolean acatar, String parecer) {
        if (acatar) {
            solicitacao.acatar(this, parecer);
            return;
        }
        solicitacao.rejeitar(this, parecer);
    }

    public void avaliarDesbloqueio(SolicitacaoDesbloqueio solicitacao, boolean acatar, String parecer,
                                   Integer diasPenalidade) {
        if (acatar) {
            solicitacao.acatar(this, parecer);
            return;
        }
        solicitacao.rejeitar(this, parecer, diasPenalidade);
    }

    public UUID getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDate getDataNomeacao() {
        return dataNomeacao;
    }

    public void setDataNomeacao(LocalDate dataNomeacao) {
        this.dataNomeacao = dataNomeacao;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDate getDataRevogacao() {
        return dataRevogacao;
    }

    public void setDataRevogacao(LocalDate dataRevogacao) {
        this.dataRevogacao = dataRevogacao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PerfilAdministrador other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}