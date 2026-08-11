package com.github.viniciushfc.inventario.reposicao.domain;

import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemParaRepor(
        UUID itemId,
        String nome,
        String categoria,
        UnidadeMedida unidadeMedida,
        BigDecimal saldoAtual,
        BigDecimal estoqueMinimo,
        BigDecimal quantidadeSugerida,
        Urgencia urgencia) {

    /** Regra R-03: repoe ate o minimo, nao ate um estoque alvo. */
    public static ItemParaRepor calcular(UUID itemId, String nome, String categoria,
                                         UnidadeMedida unidadeMedida,
                                         BigDecimal saldoAtual, BigDecimal estoqueMinimo) {
        return new ItemParaRepor(
                itemId, nome, categoria, unidadeMedida, saldoAtual, estoqueMinimo,
                estoqueMinimo.subtract(saldoAtual),
                Urgencia.classificar(saldoAtual, estoqueMinimo));
    }
}
