package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class SalaDeAula extends Espaco {

    @Column(nullable = false)
    private Integer area;

    protected SalaDeAula() {
    }

    public SalaDeAula(String nome, String departamento, Integer capacidade, Integer qtdProjetores, Integer area) {
        super(nome, departamento, capacidade, qtdProjetores);
        this.area = area;
    }

    @Override
    public boolean podeSerReservadoPor(Usuario usuario) {
        if (usuario == null || usuario.estaBloqueado() || isReservado()) {
            return false;
        }
        return usuario.getVinculos().stream().anyMatch(Vinculo::podeReservarSalaAula);
    }

    public Integer getArea() {
        return area;
    }

    public void setArea(Integer area) {
        this.area = area;
    }
}