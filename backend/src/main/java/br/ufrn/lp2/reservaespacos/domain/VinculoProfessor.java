package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class VinculoProfessor extends Vinculo {

    @Column(nullable = false, unique = true)
    private String matricula;

    @ManyToMany
    @JoinTable(
        name = "professor_laboratorio",
        joinColumns = @JoinColumn(name = "professor_id"),
        inverseJoinColumns = @JoinColumn(name = "laboratorio_id")
    )
    private List<Laboratorio> laboratorios = new ArrayList<>();

    protected VinculoProfessor() {
    }

    public VinculoProfessor(Usuario usuario, String matricula, LocalDate dataInicio) {
        super(usuario, dataInicio);
        this.matricula = matricula;
    }

    @Override
    public boolean podeReservarSalaAula() {
        return isAtivo();
    }

    @Override
    public boolean podeReservarLaboratorio(Laboratorio laboratorio) {
        return isAtivo() && laboratorios.contains(laboratorio);
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public List<Laboratorio> getLaboratorios() {
        return laboratorios;
    }
}