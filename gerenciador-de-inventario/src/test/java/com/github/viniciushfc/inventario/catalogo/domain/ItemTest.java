package com.github.viniciushfc.inventario.catalogo.domain;

import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Item: invariantes de saldo e cadastro")
class ItemTest {

    private static final Categoria ALIMENTO = new Categoria("Alimento", null);

    private Item arroz(String estoqueMinimo) {
        return new Item("Arroz", ALIMENTO, UnidadeMedida.KG, new BigDecimal(estoqueMinimo));
    }

    @Test
    void deveComecarComSaldoZero() {
        assertThat(arroz("5").getSaldo()).isEqualByComparingTo("0");
    }

    @Test
    void deveSomarEntradaAoSaldo() {
        Item item = arroz("5");

        item.ajustarSaldo(new BigDecimal("3.5"));

        assertThat(item.getSaldo()).isEqualByComparingTo("3.5");
    }

    @Test
    void deveSubtrairSaidaDoSaldo() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("10"));

        item.ajustarSaldo(new BigDecimal("-4"));

        assertThat(item.getSaldo()).isEqualByComparingTo("6");
    }

    @Test
    @DisplayName("RN-02: saida nao pode deixar o saldo negativo")
    void naoDevePermitirSaldoNegativo() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("1.5"));

        assertThatThrownBy(() -> item.ajustarSaldo(new BigDecimal("-2")))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessageContaining("1.500")
                .hasMessageContaining("2");

        assertThat(item.getSaldo())
                .as("saldo permanece intacto apos a recusa")
                .isEqualByComparingTo("1.5");
    }

    @Test
    void devePermitirSaidaQueZeraOSaldoExatamente() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("2"));

        item.ajustarSaldo(new BigDecimal("-2"));

        assertThat(item.getSaldo()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("C-02: atualizar cadastro nao altera o saldo")
    void naoDeveAlterarSaldoAoAtualizarCadastro() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("7"));

        item.atualizarCadastro("Arroz integral", ALIMENTO, UnidadeMedida.KG, new BigDecimal("8"));

        assertThat(item.getSaldo()).isEqualByComparingTo("7");
        assertThat(item.getEstoqueMinimo()).isEqualByComparingTo("8");
    }

    @Test
    @DisplayName("RN-06: item inativo nao recebe movimentacao")
    void naoDeveAceitarMovimentacaoQuandoInativo() {
        Item item = arroz("5");
        item.inativar();

        assertThatThrownBy(item::exigirAtivo)
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    void naoDeveAceitarEstoqueMinimoNegativo() {
        assertThatThrownBy(() -> arroz("-1"))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void deveNormalizarNomeIgnorandoCaixaEAcento() {
        Item item = new Item("  Açúcar  ", ALIMENTO, UnidadeMedida.KG, BigDecimal.ONE);

        assertThat(item.getNome()).isEqualTo("Açúcar");
        assertThat(item.getNomeNormalizado()).isEqualTo("acucar");
    }

    @Test
    void devePrecisarReposicaoQuandoSaldoAbaixoDoMinimo() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("4.999"));

        assertThat(item.precisaReposicao()).isTrue();
    }

    @Test
    void naoDevePrecisarReposicaoQuandoSaldoIgualAoMinimo() {
        Item item = arroz("5");
        item.ajustarSaldo(new BigDecimal("5"));

        assertThat(item.precisaReposicao()).isFalse();
    }

    @Test
    @DisplayName("C-04: estoque minimo zero e o opt-out da lista de compras")
    void naoDevePrecisarReposicaoQuandoEstoqueMinimoZero() {
        assertThat(arroz("0").precisaReposicao()).isFalse();
    }

    @Test
    @DisplayName("R-01: item inativo fica fora da lista de compras")
    void naoDevePrecisarReposicaoQuandoInativo() {
        Item item = arroz("5");
        item.inativar();

        assertThat(item.precisaReposicao()).isFalse();
    }
}
