package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;

import java.time.LocalDateTime;
import java.util.UUID;

/** Campos nulos nao filtram. */
public record FiltroDeMovimentacoes(
        UUID itemId,
        TipoMovimentacao tipo,
        LocalDateTime de,
        LocalDateTime ate) {
}
