package com.github.viniciushfc.inventario.shared.application;

import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Fatiamento de lista ja carregada.
 *
 * <p>Usado onde a ordenacao depende de regra de negocio que o banco nao
 * conhece -- urgencia de reposicao, saldo acumulado do extrato. Nesses casos a
 * paginacao limita o tamanho da resposta, nao o trabalho da consulta.
 */
public final class Paginas {

    private Paginas() {
    }

    public static <T> List<T> fatiar(List<T> itens, Pageable pageable) {
        int inicio = (int) Math.min(pageable.getOffset(), itens.size());
        int fim = Math.min(inicio + pageable.getPageSize(), itens.size());

        return itens.subList(inicio, fim);
    }
}
