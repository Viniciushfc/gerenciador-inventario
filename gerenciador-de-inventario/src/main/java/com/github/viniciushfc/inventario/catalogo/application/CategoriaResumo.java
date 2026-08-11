package com.github.viniciushfc.inventario.catalogo.application;

import com.github.viniciushfc.inventario.catalogo.domain.Categoria;

import java.util.UUID;

public record CategoriaResumo(UUID identificador, String nome, String descricao) {

    static CategoriaResumo de(Categoria categoria) {
        return new CategoriaResumo(
                categoria.getIdentificador(),
                categoria.getNome(),
                categoria.getDescricao());
    }
}
