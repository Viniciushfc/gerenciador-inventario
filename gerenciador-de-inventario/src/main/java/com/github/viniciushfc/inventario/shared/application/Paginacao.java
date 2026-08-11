package com.github.viniciushfc.inventario.shared.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Metadados de pagina para respostas que carregam um cabecalho proprio e nao
 * podem ser um {@code Page} puro -- o extrato tem saldo atual, a lista de
 * compras tem o momento em que foi gerada.
 *
 * <p>Os campos espelham os nomes do {@code Page} do Spring Data para que o
 * cliente veja a mesma semantica em toda a API.
 */
public record Paginacao(int pagina, int tamanho, long totalDeElementos, int totalDePaginas) {

    public static Paginacao de(Page<?> pagina) {
        return new Paginacao(pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages());
    }

    /** Para colecoes fatiadas em memoria, onde nao existe um {@code Page}. */
    public static Paginacao de(Pageable pageable, long totalDeElementos) {
        int tamanho = pageable.getPageSize();
        int totalDePaginas = (int) Math.ceil((double) totalDeElementos / tamanho);

        return new Paginacao(pageable.getPageNumber(), tamanho, totalDeElementos, totalDePaginas);
    }
}
