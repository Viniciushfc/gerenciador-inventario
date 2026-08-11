package com.github.viniciushfc.inventario.reposicao.domain;

import java.math.BigDecimal;

/**
 * Derivada do estado atual, nunca armazenada: um campo persistido precisaria
 * ser recalculado a cada movimentacao e divergiria na primeira que escapasse.
 *
 * <p>A ordem de declaracao e a ordem de leitura da lista -- mais urgente primeiro.
 */
public enum Urgencia {

    /** Acabou. */
    CRITICA,

    /** Acaba antes da proxima compra. */
    ALTA,

    /** Esta na hora. */
    NORMAL;

    private static final BigDecimal METADE = new BigDecimal("0.5");

    public static Urgencia classificar(BigDecimal saldo, BigDecimal estoqueMinimo) {
        if (saldo.signum() == 0) {
            return CRITICA;
        }
        if (saldo.compareTo(estoqueMinimo.multiply(METADE)) <= 0) {
            return ALTA;
        }
        return NORMAL;
    }
}
