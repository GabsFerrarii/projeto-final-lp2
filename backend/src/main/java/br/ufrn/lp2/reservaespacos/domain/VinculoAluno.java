package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;

@Entity
public class VinculoAluno extends Vinculo {

    @Column(nullable = false, unique = true)
    private String matricula;

    @OneToOne(mappedBy = "aluno")
    private Bolsa bolsa;

    protected VinculoAluno() {
    }

    public VinculoAluno(Usuario usuario, String matricula, LocalDate dataInicio) {
        super(usuario, dataInicio);
        this.matricula = matricula;
    }

    public boolean isBolsista() {
        return bolsa != null && bolsa.isAtivo() && isAtivo();
    }

    @Override
    public boolean podeReservarSalaAula() {
        return isAtivo();
    }

    @Override
    public boolean podeReservarLaboratorio(Laboratorio laboratorio) {
        return isBolsista() && bolsa.getLaboratorio().equals(laboratorio);
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Bolsa getBolsa() {
        return bolsa;
    }

    public void setBolsa(Bolsa bolsa) {
        this.bolsa = bolsa;
    }
}