package br.ufrn.lp2.reservaespacos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Auditorio extends Espaco {

    @Column(nullable = false)
    private boolean possuiSistemaDeSom;

    protected Auditorio() {
    }

    public Auditorio(String nome, String departamento, Integer capacidade, Integer qtdProjetores,
                     boolean possuiSistemaDeSom) {
        super(nome, departamento, capacidade, qtdProjetores);
        this.possuiSistemaDeSom = possuiSistemaDeSom;
    }

    @Override
    public boolean podeSerReservadoPor(Usuario usuario) {
        return usuario != null && !usuario.estaBloqueado() && !isReservado();
    }

    public boolean isPossuiSistemaDeSom() {
        return possuiSistemaDeSom;
    }

    public void setPossuiSistemaDeSom(boolean possuiSistemaDeSom) {
        this.possuiSistemaDeSom = possuiSistemaDeSom;
    }
}