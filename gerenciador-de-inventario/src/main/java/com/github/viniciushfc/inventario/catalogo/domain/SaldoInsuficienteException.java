package com.github.viniciushfc.inventario.catalogo.domain;

import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;

import java.math.BigDecimal;

public class SaldoInsuficienteException extends RegraDeNegocioException {

    public SaldoInsuficienteException(String item, BigDecimal saldo,
                                      BigDecimal solicitado, UnidadeMedida unidade) {
        super("Item '%s' tem saldo %s %s, saida solicitada de %s %s"
                .formatted(item, saldo.toPlainString(), unidade.getSimbolo(),
                        solicitado.toPlainString(), unidade.getSimbolo()));
    }
}
