package com.github.viniciushfc.inventario.catalogo.application;

import com.github.viniciushfc.inventario.catalogo.domain.Item;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A projecao que o catalogo escolhe mostrar ao mundo.
 *
 * <p>Outros modulos nunca recebem {@code Item}: expor a entidade deixaria
 * qualquer um mutar o agregado por fora das regras.
 */
public record ItemResumo(
        UUID identificador,
        String nome,
        String categoria,
        UnidadeMedida unidadeMedida,
        BigDecimal saldo,
        BigDecimal estoqueMinimo,
        boolean ativo) {

    static ItemResumo de(Item item) {
        return new ItemResumo(
                item.getIdentificador(),
                item.getNome(),
                item.getCategoria().getNome(),
                item.getUnidadeMedida(),
                item.getSaldo(),
                item.getEstoqueMinimo(),
                item.isAtivo());
    }
}
