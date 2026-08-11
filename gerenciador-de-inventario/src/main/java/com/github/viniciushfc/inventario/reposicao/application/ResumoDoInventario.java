package com.github.viniciushfc.inventario.reposicao.application;

/** Em um numero: precisa ir ao mercado? Nao pagina -- sao quatro contagens. */
public record ResumoDoInventario(long critica, long alta, long normal, long total) {
}
