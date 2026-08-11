package com.github.viniciushfc.inventario.catalogo.domain;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Reduz um nome a sua forma comparavel: sem acento, sem caixa, sem espaco
 * sobrando. E o que sustenta a regra C-01 -- "Arroz", "arroz" e "ARROZ  " sao
 * o mesmo item, e duplicata fragmentaria o saldo.
 */
public final class Normalizador {

    private static final String MARCAS_DE_ACENTO = "\\p{InCombiningDiacriticalMarks}+";

    private Normalizador() {
    }

    public static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll(MARCAS_DE_ACENTO, "")
                .toLowerCase(Locale.ROOT);
    }
}
