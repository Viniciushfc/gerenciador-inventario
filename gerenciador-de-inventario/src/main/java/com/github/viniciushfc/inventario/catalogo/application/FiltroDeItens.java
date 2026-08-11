package com.github.viniciushfc.inventario.catalogo.application;

import java.util.UUID;

/** Campos nulos nao filtram. {@code ativo} nulo traz apenas ativos (regra C-03). */
public record FiltroDeItens(UUID categoriaId, Boolean ativo, String nome) {

    public Boolean ativoOuPadrao() {
        return ativo == null ? Boolean.TRUE : ativo;
    }
}
