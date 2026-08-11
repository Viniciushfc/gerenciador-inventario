package com.github.viniciushfc.inventario.movimentacao.domain;

import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Movimentacao: invariantes do livro-caixa")
class MovimentacaoTest {

    private static final UUID ITEM = UUID.randomUUID();

    private Movimentacao movimentacao(TipoMovimentacao tipo, String quantidade, LocalDateTime dataHora) {
        return new Movimentacao(ITEM, tipo, new BigDecimal(quantidade), dataHora, null);
    }

    @Test
    @DisplayName("O sinal vem do tipo, nao da quantidade")
    void deveDerivarDeltaPositivoDaEntrada() {
        assertThat(movimentacao(TipoMovimentacao.ENTRADA, "5", null).deltaDeSaldo())
                .isEqualByComparingTo("5");
    }

    @Test
    void deveDerivarDeltaNegativoDaSaida() {
        assertThat(movimentacao(TipoMovimentacao.SAIDA, "5", null).deltaDeSaldo())
                .isEqualByComparingTo("-5");
    }

    @Test
    @DisplayName("M-02: quantidade zero nao e fato, e ruido")
    void naoDeveAceitarQuantidadeZero() {
        assertThatThrownBy(() -> movimentacao(TipoMovimentacao.SAIDA, "0", null))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void naoDeveAceitarQuantidadeNegativa() {
        assertThatThrownBy(() -> movimentacao(TipoMovimentacao.SAIDA, "-2", null))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("M-05: registra-se o que aconteceu, nao o que se planeja")
    void naoDeveAceitarDataFutura() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);

        assertThatThrownBy(() -> movimentacao(TipoMovimentacao.ENTRADA, "1", amanha))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("futuro");
    }

    @Test
    void deveUsarAgoraQuandoDataNaoInformada() {
        LocalDateTime antes = LocalDateTime.now().minusSeconds(1);

        Movimentacao registrada = movimentacao(TipoMovimentacao.ENTRADA, "1", null);

        assertThat(registrada.getDataHora()).isAfter(antes);
    }
}
