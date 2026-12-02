package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;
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
        if (dataFim == null) {
            this.dataFim = LocalDate.now();
        }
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
}