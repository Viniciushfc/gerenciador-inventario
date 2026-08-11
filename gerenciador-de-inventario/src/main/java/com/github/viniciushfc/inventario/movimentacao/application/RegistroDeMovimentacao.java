package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** {@code dataHora} nula significa agora. */
public record RegistroDeMovimentacao(
        UUID itemId,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        LocalDateTime dataHora,
        String observacao) {
}
