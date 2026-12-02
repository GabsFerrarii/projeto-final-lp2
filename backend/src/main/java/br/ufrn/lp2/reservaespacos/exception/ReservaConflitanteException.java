package br.ufrn.lp2.reservaespacos.exception;

public class ReservaConflitanteException extends RuntimeException {
    public ReservaConflitanteException(String mensagem) {
        super(mensagem);
    }
}
