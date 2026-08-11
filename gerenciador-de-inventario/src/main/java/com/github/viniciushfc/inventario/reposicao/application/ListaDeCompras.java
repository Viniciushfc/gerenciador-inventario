package com.github.viniciushfc.inventario.reposicao.application;

import com.github.viniciushfc.inventario.shared.application.Paginacao;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sempre calculada na hora (R-04): uma lista salva desatualiza na proxima
 * movimentacao, e lista de compras errada e pior que nenhuma.
 *
 * <p>Vive em {@code application}, e nao em {@code domain}, porque e o objeto de
 * saida de um caso de uso -- agrupamento e paginacao sao forma de apresentar,
 * nao regra de negocio. A regra ({@code ItemParaRepor}, {@code Urgencia}) fica
 * no dominio.
 */
public record ListaDeCompras(LocalDateTime geradaEm, Paginacao paginacao, List<GrupoPorCategoria> grupos) {
}
