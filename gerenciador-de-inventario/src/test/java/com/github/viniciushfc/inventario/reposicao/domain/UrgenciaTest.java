package com.github.viniciushfc.inventario.reposicao.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Urgencia: fronteiras da classificacao")
class UrgenciaTest {

    @ParameterizedTest(name = "saldo {0} com minimo {1} -> {2}")
    @CsvSource({
            "0,    10, CRITICA",
            "0.001, 10, ALTA",
            "5,    10, ALTA",
            "5.001, 10, NORMAL",
            "9.999, 10, NORMAL"
    })
    void deveClassificarPelaProporcaoDoMinimo(String saldo, String minimo, Urgencia esperada) {
        assertThat(Urgencia.classificar(new BigDecimal(saldo), new BigDecimal(minimo)))
                .isEqualTo(esperada);
    }

    @Test
    @DisplayName("A ordem de declaracao e a ordem de leitura da lista")
    void deveOrdenarDaMaisUrgenteParaAMenos() {
        assertThat(Urgencia.values())
                .containsExactly(Urgencia.CRITICA, Urgencia.ALTA, Urgencia.NORMAL);
    }
}
