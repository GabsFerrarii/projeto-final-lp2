package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Laboratorio extends Espaco {

    @OneToMany(mappedBy = "laboratorio")
    private List<Bolsa> bolsistas = new ArrayList<>();

    @ManyToMany(mappedBy = "laboratorios")
    private List<VinculoProfessor> professores = new ArrayList<>();

    protected Laboratorio() {
    }

    public Laboratorio(String nome, String departamento, Integer capacidade, Integer qtdProjetores) {
        super(nome, departamento, capacidade, qtdProjetores);
    }

    @Override
    public boolean podeSerReservadoPor(Usuario usuario) {
        if (isExcluido() || usuario == null || usuario.estaBloqueado()) {
            return false;
        }
        return usuario.getVinculos().stream().anyMatch(vinculo -> vinculo.podeReservarLaboratorio(this));
    }

    public List<Bolsa> getBolsistas() {
        return bolsistas;
    }

    public List<VinculoProfessor> getProfessores() {
        return professores;
    }
}
