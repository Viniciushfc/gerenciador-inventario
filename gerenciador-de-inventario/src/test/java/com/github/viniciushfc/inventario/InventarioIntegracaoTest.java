package com.github.viniciushfc.inventario;

import com.github.viniciushfc.inventario.catalogo.application.CategoriaResumo;
import com.github.viniciushfc.inventario.catalogo.application.CategoriaService;
import com.github.viniciushfc.inventario.catalogo.application.DadosDaCategoria;
import com.github.viniciushfc.inventario.catalogo.application.DadosDoItem;
import com.github.viniciushfc.inventario.catalogo.application.ItemResumo;
import com.github.viniciushfc.inventario.catalogo.application.ItemService;
import com.github.viniciushfc.inventario.catalogo.domain.SaldoInsuficienteException;
import com.github.viniciushfc.inventario.movimentacao.application.Extrato;
import com.github.viniciushfc.inventario.movimentacao.application.FiltroDeMovimentacoes;
import com.github.viniciushfc.inventario.movimentacao.application.MovimentacaoService;
import com.github.viniciushfc.inventario.movimentacao.application.RegistroDeMovimentacao;
import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;
import com.github.viniciushfc.inventario.reposicao.application.ReposicaoService;
import com.github.viniciushfc.inventario.reposicao.application.ListaDeCompras;
import com.github.viniciushfc.inventario.reposicao.domain.Urgencia;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Atravessa os tres modulos com banco de verdade. E aqui que a atomicidade
 * entre registro e saldo (RN-04) pode ser observada -- teste unitario nao a alcanca.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:integracao;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DisplayName("Fluxo completo: cadastro, movimentacao e lista de compras")
class InventarioIntegracaoTest {

    @Autowired
    private ItemService itens;

    @Autowired
    private CategoriaService categorias;

    @Autowired
    private MovimentacaoService movimentacoes;

    @Autowired
    private ReposicaoService reposicao;

    private UUID arroz;

    @BeforeEach
    void cadastrarArroz() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        CategoriaResumo alimento = categorias.cadastrar(new DadosDaCategoria("Alimento " + sufixo, null));

        arroz = itens.cadastrar(new DadosDoItem("Arroz " + sufixo, alimento.identificador(),
                UnidadeMedida.KG, new BigDecimal("5"))).identificador();
    }

    @Test
    void deveSomarEntradaAoSaldoDoItem() {
        movimentacoes.registrar(entrada("5"));

        assertThat(itens.buscarItem(arroz).saldo()).isEqualByComparingTo("5");
    }

    @Test
    void deveSubtrairSaidaDoSaldoDoItem() {
        movimentacoes.registrar(entrada("5"));

        var registrada = movimentacoes.registrar(saida("2"));

        assertThat(registrada.saldoResultante()).isEqualByComparingTo("3");
        assertThat(itens.buscarItem(arroz).saldo()).isEqualByComparingTo("3");
    }

    @Test
    @DisplayName("RN-04: saida recusada nao deixa registro orfao no historico")
    void naoDeveRegistrarMovimentacaoQuandoSaldoInsuficiente() {
        movimentacoes.registrar(entrada("1"));
        long registrosAntes = registrosDoArroz();

        assertThatThrownBy(() -> movimentacoes.registrar(saida("2")))
                .isInstanceOf(SaldoInsuficienteException.class);

        assertThat(registrosDoArroz())
                .as("a transacao aborta inteira")
                .isEqualTo(registrosAntes);
        assertThat(itens.buscarItem(arroz).saldo()).isEqualByComparingTo("1");
    }

    @Test
    @DisplayName("RN-06: item inativo nao recebe movimentacao")
    void naoDeveMovimentarItemInativo() {
        itens.inativar(arroz);

        assertThatThrownBy(() -> movimentacoes.registrar(entrada("1")))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    void deveAcumularSaldoNoExtrato() {
        movimentacoes.registrar(entrada("10"));
        movimentacoes.registrar(saida("3"));
        movimentacoes.registrar(entrada("1"));

        var extrato = movimentacoes.consultarExtrato(arroz, PageRequest.of(0, 50));

        assertThat(extrato.linhas()).hasSize(3);
        assertThat(extrato.linhas().getLast().saldoAcumulado()).isEqualByComparingTo("8");
        assertThat(extrato.saldoAtual())
                .as("o saldo materializado bate com o historico (RN-03)")
                .isEqualByComparingTo("8");
    }

    @Test
    @DisplayName("O saldo acumulado continua correto na segunda pagina do extrato")
    void devePaginarExtratoSemQuebrarOSaldoAcumulado() {
        movimentacoes.registrar(entrada("10"));
        movimentacoes.registrar(saida("3"));
        movimentacoes.registrar(entrada("1"));
        movimentacoes.registrar(saida("2"));

        var primeira = movimentacoes.consultarExtrato(arroz, PageRequest.of(0, 2));
        var segunda = movimentacoes.consultarExtrato(arroz, PageRequest.of(1, 2));

        assertThat(primeira.paginacao().totalDeElementos()).isEqualTo(4);
        assertThat(primeira.paginacao().totalDePaginas()).isEqualTo(2);
        assertThat(acumuladosDe(primeira)).containsExactly("10", "7");
        assertThat(acumuladosDe(segunda))
                .as("a segunda pagina parte de onde a primeira terminou, nao do zero")
                .containsExactly("8", "6");
        assertThat(segunda.linhas().getLast().saldoAcumulado())
                .isEqualByComparingTo(segunda.saldoAtual());
    }

    @Test
    void deveEntrarNaListaDeComprasAoConsumirAbaixoDoMinimo() {
        movimentacoes.registrar(entrada("6"));

        assertThat(nomesParaRepor()).doesNotContain(nomeDoArroz());

        movimentacoes.registrar(saida("6"));

        assertThat(nomesParaRepor()).contains(nomeDoArroz());
        assertThat(urgenciaDoArroz()).isEqualTo(Urgencia.CRITICA);
    }

    @Test
    @DisplayName("C-01: nome duplicado ignorando caixa e acento e recusado")
    void naoDeveCadastrarItemComNomeDuplicado() {
        String nome = itens.buscarItem(arroz).nome();
        UUID categoria = categorias.listar(PageRequest.of(0, 50)).getContent().getFirst().identificador();

        assertThatThrownBy(() -> itens.cadastrar(
                new DadosDoItem(nome.toUpperCase(), categoria, UnidadeMedida.KG, BigDecimal.ONE)))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("C-05: categoria com item vinculado nao e removida")
    void naoDeveRemoverCategoriaComItens() {
        UUID categoria = categorias.listar(PageRequest.of(0, 50)).stream()
                .filter(c -> c.nome().equals(itens.buscarItem(arroz).categoria()))
                .findFirst().orElseThrow().identificador();

        assertThatThrownBy(() -> categorias.remover(categoria))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("vinculado");
    }

    private java.util.List<String> acumuladosDe(Extrato extrato) {
        return extrato.linhas().stream()
                .map(linha -> linha.saldoAcumulado().stripTrailingZeros().toPlainString())
                .toList();
    }

    private RegistroDeMovimentacao entrada(String quantidade) {
        return new RegistroDeMovimentacao(arroz, TipoMovimentacao.ENTRADA,
                new BigDecimal(quantidade), null, null);
    }

    private RegistroDeMovimentacao saida(String quantidade) {
        return new RegistroDeMovimentacao(arroz, TipoMovimentacao.SAIDA,
                new BigDecimal(quantidade), null, null);
    }

    private long registrosDoArroz() {
        return movimentacoes.listar(new FiltroDeMovimentacoes(arroz, null, null, null),
                PageRequest.of(0, 50)).getTotalElements();
    }

    private String nomeDoArroz() {
        return itens.buscarItem(arroz).nome();
    }

    private java.util.List<String> nomesParaRepor() {
        ListaDeCompras lista = reposicao.gerarListaDeCompras(null, PageRequest.of(0, 50));

        return lista.grupos().stream()
                .flatMap(grupo -> grupo.itens().stream())
                .map(item -> item.nome())
                .toList();
    }

    private Urgencia urgenciaDoArroz() {
        ItemResumo item = itens.buscarItem(arroz);

        return Urgencia.classificar(item.saldo(), item.estoqueMinimo());
    }
}
