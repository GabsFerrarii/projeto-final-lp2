package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
public class Bolsa {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne
    @JoinColumn(name = "aluno_id", unique = true)
    private VinculoAluno aluno;

    @ManyToOne(optional = false)
    @JoinColumn(name = "laboratorio_id", nullable = false)
    private Laboratorio laboratorio;

    @Column(nullable = false)
    private LocalDate dataInicio;

    private LocalDate dataFim;

    @Column(nullable = false)
    private boolean ativo;

    protected Bolsa() {
    }

    public Bolsa(VinculoAluno aluno, Laboratorio laboratorio, LocalDate dataInicio) {
        this.aluno = aluno;
        this.laboratorio = laboratorio;
        this.dataInicio = dataInicio;
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public void reativar(Laboratorio laboratorio, LocalDate dataInicio, LocalDate dataFim) {
        if (laboratorio == null || dataInicio == null) {
            throw new IllegalArgumentException("Laboratorio e data de inicio sao obrigatorios");
        }
        this.laboratorio = laboratorio;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.ativo = true;
    }

    public UUID getId() {
        return id;
    }

    public VinculoAluno getAluno() {
        return aluno;
    }

    public void setAluno(VinculoAluno aluno) {
        this.aluno = aluno;
    }

    public Laboratorio getLaboratorio() {
        return laboratorio;
    }

    public void setLaboratorio(Laboratorio laboratorio) {
        this.laboratorio = laboratorio;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public boolean isAtivo() {
        return ativo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Bolsa other)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}