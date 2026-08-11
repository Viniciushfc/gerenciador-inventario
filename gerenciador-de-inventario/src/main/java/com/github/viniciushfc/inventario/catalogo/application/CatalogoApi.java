package com.github.viniciushfc.inventario.catalogo.application;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A unica porta de entrada do catalogo para os outros modulos.
 *
 * <p>Quem depende daqui nao conhece {@code Item}, {@code Categoria} nem os
 * repositorios -- so este contrato e {@link ItemResumo}.
 */
public interface CatalogoApi {

    ItemResumo buscarItem(UUID itemId);

    /**
     * Busca em lote, para quem precisa resolver varios itens de uma vez.
     * Ids inexistentes ficam ausentes do mapa em vez de lancar.
     */
    Map<UUID, ItemResumo> buscarItens(Collection<UUID> itemIds);

    /**
     * Aplica um delta assinado ao saldo do item.
     *
     * @throws com.github.viniciushfc.inventario.catalogo.domain.SaldoInsuficienteException
     *         se o saldo ficaria negativo
     */
    ItemResumo ajustarSaldo(UUID itemId, BigDecimal delta);

    List<ItemResumo> listarItensAbaixoDoMinimo();
}
