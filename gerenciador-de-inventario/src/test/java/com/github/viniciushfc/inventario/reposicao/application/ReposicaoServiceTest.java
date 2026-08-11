package com.github.viniciushfc.inventario.reposicao.application;

import com.github.viniciushfc.inventario.catalogo.application.CatalogoApi;
import com.github.viniciushfc.inventario.catalogo.application.ItemResumo;
import com.github.viniciushfc.inventario.reposicao.domain.ItemParaRepor;
import com.github.viniciushfc.inventario.reposicao.domain.Urgencia;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sem Spring e sem banco: o caso de uso depende de um port, entao o teste
 * fornece a implementacao. E o retorno pratico da inversao de dependencia.
 */
@DisplayName("ReposicaoService: montagem da lista de compras")
class ReposicaoServiceTest {

    private static final Pageable PAGINA_UNICA = PageRequest.of(0, 50);

    private ItemResumo item(String nome, String categoria, String saldo, String minimo) {
        return new ItemResumo(UUID.randomUUID(), nome, categoria, UnidadeMedida.UNIDADE,
                new BigDecimal(saldo), new BigDecimal(minimo), true);
    }

    private ReposicaoService servicoCom(ItemResumo... itens) {
        return new ReposicaoService(new CatalogoFalso(List.of(itens)));
    }

    @Test
    @DisplayName("R-03: sugere o que falta para atingir o minimo")
    void deveCalcularQuantidadeSugerida() {
        ListaDeCompras lista = servicoCom(item("Detergente", "Limpeza", "1", "3"))
                .gerarListaDeCompras(null, PAGINA_UNICA);

        ItemParaRepor detergente = lista.grupos().getFirst().itens().getFirst();

        assertThat(detergente.quantidadeSugerida()).isEqualByComparingTo("2");
        assertThat(detergente.urgencia())
                .as("saldo 1 esta em metade do minimo 3, entao ja e ALTA")
                .isEqualTo(Urgencia.ALTA);
    }

    @Test
    void deveAgruparPorCategoriaEmOrdemAlfabetica() {
        ListaDeCompras lista = servicoCom(
                item("Sabao", "Limpeza", "0", "2"),
                item("Arroz", "Alimento", "0", "5"),
                item("Shampoo", "Higiene", "0", "1")
        ).gerarListaDeCompras(null, PAGINA_UNICA);

        assertThat(lista.grupos())
                .extracting(GrupoPorCategoria::categoria)
                .containsExactly("Alimento", "Higiene", "Limpeza");
    }

    @Test
    @DisplayName("Dentro do grupo: urgencia primeiro, nome depois")
    void deveOrdenarPorUrgenciaDentroDoGrupo() {
        ListaDeCompras lista = servicoCom(
                item("Feijao", "Alimento", "8", "10"),
                item("Arroz", "Alimento", "0", "5"),
                item("Acucar", "Alimento", "1", "10")
        ).gerarListaDeCompras(null, PAGINA_UNICA);

        assertThat(lista.grupos().getFirst().itens())
                .extracting(ItemParaRepor::nome)
                .containsExactly("Arroz", "Acucar", "Feijao");
    }

    @Test
    void deveFiltrarPorUrgencia() {
        ListaDeCompras lista = servicoCom(
                item("Arroz", "Alimento", "0", "5"),
                item("Feijao", "Alimento", "8", "10")
        ).gerarListaDeCompras(Urgencia.CRITICA, PAGINA_UNICA);

        assertThat(lista.paginacao().totalDeElementos()).isEqualTo(1);
        assertThat(lista.grupos().getFirst().itens().getFirst().nome()).isEqualTo("Arroz");
    }

    @Test
    @DisplayName("R-05: nao faltar nada e uma resposta valida")
    void deveRetornarListaVaziaQuandoNadaFalta() {
        ListaDeCompras lista = servicoCom().gerarListaDeCompras(null, PAGINA_UNICA);

        assertThat(lista.paginacao().totalDeElementos()).isZero();
        assertThat(lista.grupos()).isEmpty();
    }

    @Test
    void deveResumirContagemPorUrgencia() {
        ResumoDoInventario resumo = servicoCom(
                item("Arroz", "Alimento", "0", "5"),
                item("Sabao", "Limpeza", "0", "2"),
                item("Acucar", "Alimento", "1", "10"),
                item("Feijao", "Alimento", "8", "10")
        ).resumir();

        assertThat(resumo).isEqualTo(new ResumoDoInventario(2, 1, 1, 4));
    }

    @Test
    @DisplayName("A pagina e uma fatia contigua da ordem categoria/urgencia/nome")
    void devePaginarPreservandoAOrdemDaLista() {
        ReposicaoService servico = servicoCom(
                item("Sabao", "Limpeza", "0", "2"),
                item("Arroz", "Alimento", "0", "5"),
                item("Feijao", "Alimento", "8", "10"),
                item("Shampoo", "Higiene", "0", "1"));

        ListaDeCompras primeira = servico.gerarListaDeCompras(null, PageRequest.of(0, 2));
        ListaDeCompras segunda = servico.gerarListaDeCompras(null, PageRequest.of(1, 2));

        assertThat(primeira.paginacao().totalDeElementos()).isEqualTo(4);
        assertThat(primeira.paginacao().totalDePaginas()).isEqualTo(2);
        assertThat(nomesDe(primeira)).containsExactly("Arroz", "Feijao");
        assertThat(nomesDe(segunda)).containsExactly("Shampoo", "Sabao");
    }

    @Test
    @DisplayName("Uma categoria que cruza a fronteira da pagina nao se perde")
    void deveManterCategoriaDivididaEntrePaginas() {
        ReposicaoService servico = servicoCom(
                item("Arroz", "Alimento", "0", "5"),
                item("Feijao", "Alimento", "8", "10"),
                item("Sabao", "Limpeza", "0", "2"));

        ListaDeCompras primeira = servico.gerarListaDeCompras(null, PageRequest.of(0, 1));
        ListaDeCompras segunda = servico.gerarListaDeCompras(null, PageRequest.of(1, 1));

        assertThat(primeira.grupos()).singleElement()
                .extracting(GrupoPorCategoria::categoria).isEqualTo("Alimento");
        assertThat(segunda.grupos()).singleElement()
                .extracting(GrupoPorCategoria::categoria).isEqualTo("Alimento");
        assertThat(nomesDe(primeira)).containsExactly("Arroz");
        assertThat(nomesDe(segunda)).containsExactly("Feijao");
    }

    @Test
    void deveDevolverPaginaVaziaAlemDoFim() {
        ListaDeCompras alem = servicoCom(item("Arroz", "Alimento", "0", "5"))
                .gerarListaDeCompras(null, PageRequest.of(5, 10));

        assertThat(alem.grupos()).isEmpty();
        assertThat(alem.paginacao().totalDeElementos()).isEqualTo(1);
    }

    private List<String> nomesDe(ListaDeCompras lista) {
        return lista.grupos().stream()
                .flatMap(grupo -> grupo.itens().stream())
                .map(ItemParaRepor::nome)
                .toList();
    }

    /** Devolve exatamente o que o catalogo devolveria: itens ja filtrados. */
    private record CatalogoFalso(List<ItemResumo> abaixoDoMinimo) implements CatalogoApi {

        @Override
        public ItemResumo buscarItem(UUID itemId) {
            throw new UnsupportedOperationException("nao usado por este caso de uso");
        }

        @Override
        public Map<UUID, ItemResumo> buscarItens(Collection<UUID> itemIds) {
            throw new UnsupportedOperationException("nao usado por este caso de uso");
        }

        @Override
        public ItemResumo ajustarSaldo(UUID itemId, BigDecimal delta) {
            throw new UnsupportedOperationException("reposicao nao escreve");
        }

        @Override
        public List<ItemResumo> listarItensAbaixoDoMinimo() {
            return abaixoDoMinimo;
        }
    }
}
