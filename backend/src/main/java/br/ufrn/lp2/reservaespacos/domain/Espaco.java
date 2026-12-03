package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.util.Objects;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Espaco {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String departamento;

    @Column(nullable = false)
    private Integer capacidade;

    @Column(nullable = false)
    private boolean reservado;

    @Column(nullable = false)
    private Integer qtdProjetores;

    // Nulo representa registros criados antes da introducao da exclusao logica.
    private Boolean excluido;

    protected Espaco() {
    }

    protected Espaco(String nome, String departamento, Integer capacidade, Integer qtdProjetores) {
        this.nome = nome;
        this.departamento = departamento;
        this.capacidade = capacidade;
        this.qtdProjetores = qtdProjetores;
        this.reservado = false;
        this.excluido = false;
    }

    public abstract boolean podeSerReservadoPor(Usuario usuario);

    public boolean isExcluido() {
        return Boolean.TRUE.equals(excluido);
    }

    public void excluir() {
        this.excluido = true;
    }

    void liberarEspaco() {
        this.reservado = false;
    }

    void reservarEspaco() {
        this.reservado = true;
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

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public boolean isReservado() {
        return reservado;
    }

    public void setReservado(boolean reservado) {
        this.reservado = reservado;
    }

    public Integer getQtdProjetores() {
        return qtdProjetores;
    }

    public void setQtdProjetores(Integer qtdProjetores) {
        this.qtdProjetores = qtdProjetores;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Espaco other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
