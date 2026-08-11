package com.github.viniciushfc.inventario.reposicao.application;

import com.github.viniciushfc.inventario.reposicao.domain.ItemParaRepor;

import java.util.List;

public record GrupoPorCategoria(String categoria, List<ItemParaRepor> itens) {
}
