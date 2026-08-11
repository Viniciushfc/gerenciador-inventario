package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.movimentacao.domain.Movimentacao;
import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * {@code saldoResultante} vem na resposta porque e a informacao que a pessoa
 * quer logo depois de registrar -- evita uma segunda chamada.
 */
public record MovimentacaoResumo(
        UUID identificador,
        UUID itemId,
        String itemNome,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        BigDecimal saldoResultante,
        LocalDateTime dataHora,
        String observacao) {

    static MovimentacaoResumo de(Movimentacao movimentacao, String itemNome, BigDecimal saldoResultante) {
        return new MovimentacaoResumo(
                movimentacao.getIdentificador(),
                movimentacao.getItemId(),
                itemNome,
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                saldoResultante,
                movimentacao.getDataHora(),
                movimentacao.getObservacao());
    }
}
