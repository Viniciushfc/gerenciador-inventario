package com.github.viniciushfc.inventario.shared.domain;

/**
 * Vocabulario dos tres modulos de dominio: {@code catalogo} armazena,
 * {@code movimentacao} valida contra, {@code reposicao} exibe na lista.
 */
public enum UnidadeMedida {

    UNIDADE("un"),
    KG("kg"),
    GRAMA("g"),
    LITRO("L"),
    MILILITRO("mL"),
    PACOTE("pct");

    private final String simbolo;

    UnidadeMedida(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }
}
