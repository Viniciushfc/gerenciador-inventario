package com.github.viniciushfc.inventario.movimentacao.domain;

import java.math.BigDecimal;

/**
 * O sinal mora aqui.
 *
 * <p>Quem registra a movimentacao nao escreve {@code if (tipo == SAIDA)
 * quantidade.negate()} -- esse {@code if} espalhado por varios pontos e onde
 * nasce o bug de sinal invertido.
 */
public enum TipoMovimentacao {

    ENTRADA(BigDecimal.ONE),
    SAIDA(BigDecimal.ONE.negate());

    private final BigDecimal sinal;

    TipoMovimentacao(BigDecimal sinal) {
        this.sinal = sinal;
    }

    /** Converte a quantidade (sempre positiva) no delta assinado do saldo. */
    public BigDecimal aplicarA(BigDecimal quantidade) {
        return quantidade.multiply(sinal);
    }
}
