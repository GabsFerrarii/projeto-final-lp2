package br.ufrn.lp2.reservaespacos.exception;

public class UsuarioBloqueadoException extends OperacaoNaoPermitidaException {
    public UsuarioBloqueadoException(String mensagem) {
        super(mensagem);
    }
}

