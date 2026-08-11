package com.github.viniciushfc.inventario.catalogo.application;

import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;

import java.math.BigDecimal;
import java.util.UUID;

/** Dados de cadastro e atualizacao. Nao carrega saldo: saldo so muda por movimentacao. */
public record DadosDoItem(
        String nome,
        UUID categoriaId,
        UnidadeMedida unidadeMedida,
        BigDecimal estoqueMinimo) {
}
