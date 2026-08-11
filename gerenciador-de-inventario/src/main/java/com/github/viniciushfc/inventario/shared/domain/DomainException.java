package com.github.viniciushfc.inventario.shared.domain;

/**
 * Base das falhas de regra de negocio.
 *
 * <p>Distingue o previsto do inesperado: uma {@code DomainException} descreve
 * algo que o dominio sabe recusar e vira 4xx; qualquer outra excecao e defeito
 * e vira 500.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String mensagem) {
        super(mensagem);
    }
}
