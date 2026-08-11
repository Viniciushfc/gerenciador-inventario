package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LinhaDoExtrato(
        LocalDateTime dataHora,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        BigDecimal saldoAcumulado,
        String observacao) {
}
