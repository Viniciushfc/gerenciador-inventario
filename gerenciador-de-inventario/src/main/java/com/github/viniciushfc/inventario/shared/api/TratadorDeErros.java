package com.github.viniciushfc.inventario.shared.api;

import com.github.viniciushfc.inventario.shared.domain.RecursoNaoEncontradoException;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

/**
 * Unico lugar do sistema que decide status HTTP.
 *
 * <p>O dominio lanca excecoes sem saber que HTTP existe; a traducao mora aqui.
 *
 * <p>Estende {@link ResponseEntityExceptionHandler} para que os erros que o
 * proprio Spring MVC ja classifica -- metodo nao suportado, media type
 * invalido, JSON malformado -- mantenham o status correto. Sem isso o
 * {@code @ExceptionHandler(Exception.class)} abaixo os capturaria e reportaria
 * 405 e 415 como 500, escondendo erro de cliente atras de erro de servidor.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException e,
                                                     HttpServletRequest requisicao) {
        return resposta(HttpStatus.NOT_FOUND, "Recurso nao encontrado", e.getMessage(),
                requisicao.getRequestURI());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResponse> regraDeNegocio(RegraDeNegocioException e,
                                                      HttpServletRequest requisicao) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negocio violada", e.getMessage(),
                requisicao.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> inesperado(Exception e, HttpServletRequest requisicao) {
        log.error("Erro nao tratado em {}", requisicao.getRequestURI(), e);

        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Consulte os logs do servidor.", requisicao.getRequestURI());
    }

    /** Detalha campo a campo, em vez do corpo generico da classe base. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest requisicao) {
        String detalhe = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> "%s: %s".formatted(erro.getField(), erro.getDefaultMessage()))
                .collect(Collectors.joining("; "));

        return ResponseEntity.status(status).body(
                ErroResponse.de(status.value(), "Requisicao invalida", detalhe, caminhoDe(requisicao)));
    }

    /** Da aos erros padrao do Spring MVC o mesmo corpo do resto da API. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object corpo,
                                                             HttpHeaders headers,
                                                             HttpStatusCode status,
                                                             WebRequest requisicao) {
        ErroResponse erro = ErroResponse.de(status.value(),
                HttpStatus.valueOf(status.value()).getReasonPhrase(),
                e.getMessage(),
                caminhoDe(requisicao));

        return ResponseEntity.status(status).headers(headers).body(erro);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String erro,
                                                  String detalhe, String caminho) {
        return ResponseEntity.status(status).body(ErroResponse.de(status.value(), erro, detalhe, caminho));
    }

    private String caminhoDe(WebRequest requisicao) {
        return requisicao instanceof ServletWebRequest servlet
                ? servlet.getRequest().getRequestURI()
                : requisicao.getDescription(false);
    }
}
