package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.exception.OperacaoNaoPermitidaException;
import br.ufrn.lp2.reservaespacos.exception.RecursoNaoEncontradoException;
import br.ufrn.lp2.reservaespacos.exception.ReservaConflitanteException;
import br.ufrn.lp2.reservaespacos.exception.UsuarioBloqueadoException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResponse> tratarCredenciais(BadCredentialsException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "Credenciais invalidas");
    }

    public record ErroResponse(int status, String erro, String mensagem, Instant timestamp) {
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(UsuarioBloqueadoException.class)
    public ResponseEntity<ErroResponse> tratarUsuarioBloqueado(UsuarioBloqueadoException ex) {
        return responder(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(OperacaoNaoPermitidaException.class)
    public ResponseEntity<ErroResponse> tratarOperacaoNaoPermitida(OperacaoNaoPermitidaException ex) {
        return responder(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(ReservaConflitanteException.class)
    public ResponseEntity<ErroResponse> tratarConflito(ReservaConflitanteException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErroResponse> tratarEstadoInvalido(IllegalStateException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(IllegalArgumentException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarTipoParametroInvalido(MethodArgumentTypeMismatchException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Parametro invalido: " + ex.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Corpo da requisicao invalido ou malformado");
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarViolacaoIntegridade(DataIntegrityViolationException ex) {
    return responder(HttpStatus.CONFLICT, "Registro duplicado ou violacao de integridade dos dados");
}

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String mensagem) {
        ErroResponse corpo = new ErroResponse(
            status.value(),
            status.getReasonPhrase(),
            mensagem,
            Instant.now()
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
