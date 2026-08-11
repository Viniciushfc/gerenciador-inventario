package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.shared.application.Paginacao;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record Extrato(
        UUID itemId,
        String itemNome,
        BigDecimal saldoAtual,
        Paginacao paginacao,
        List<LinhaDoExtrato> linhas) {
}
