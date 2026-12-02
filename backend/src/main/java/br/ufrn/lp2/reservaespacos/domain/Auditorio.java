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
        if (usuario == null || usuario.estaBloqueado()) {
            return false;
        }
        int qtdPessoasSolicitada = usuario.getReservas().stream()
            .filter(reserva -> this.equals(reserva.getEspaco()))
            .reduce((anterior, atual) -> atual)
            .map(Reserva::getQtdPessoas)
            .orElse(1);
        return qtdPessoasSolicitada < getCapacidade();
    }

    public boolean isPossuiSistemaDeSom() {
        return possuiSistemaDeSom;
    }

    public void setPossuiSistemaDeSom(boolean possuiSistemaDeSom) {
        this.possuiSistemaDeSom = possuiSistemaDeSom;
    }
}