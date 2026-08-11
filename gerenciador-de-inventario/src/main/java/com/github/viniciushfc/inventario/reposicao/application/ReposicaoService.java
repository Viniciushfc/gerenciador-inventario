package com.github.viniciushfc.inventario.reposicao.application;

import com.github.viniciushfc.inventario.catalogo.application.CatalogoApi;
import com.github.viniciushfc.inventario.catalogo.application.ItemResumo;
import com.github.viniciushfc.inventario.reposicao.domain.ItemParaRepor;
import com.github.viniciushfc.inventario.reposicao.domain.Urgencia;
import com.github.viniciushfc.inventario.shared.application.Paginacao;
import com.github.viniciushfc.inventario.shared.application.Paginas;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReposicaoService {

    /**
     * A ordem de leitura da lista: categoria (os corredores do mercado),
     * urgencia (se faltar tempo, o que importa ja foi pego) e nome.
     *
     * <p>Ordenar antes de agrupar e o que mantem a paginacao coerente -- uma
     * pagina e sempre uma fatia contigua dessa mesma sequencia.
     */
    private static final Comparator<ItemParaRepor> ORDEM_DA_LISTA =
            Comparator.comparing(ItemParaRepor::categoria, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(ItemParaRepor::urgencia)
                    .thenComparing(ItemParaRepor::nome, String.CASE_INSENSITIVE_ORDER);

    private final CatalogoApi catalogo;

    public ReposicaoService(CatalogoApi catalogo) {
        this.catalogo = catalogo;
    }

    /**
     * A urgencia e calculada em Java, a partir da regra do dominio, entao o
     * banco nao consegue ordenar por ela. A lista e montada inteira e depois
     * fatiada: a paginacao limita a resposta, nao a consulta -- ver D-05.
     */
    @Transactional(readOnly = true)
    public ListaDeCompras gerarListaDeCompras(Urgencia urgencia, Pageable pageable) {
        List<ItemParaRepor> todos = itensParaRepor().stream()
                .filter(item -> urgencia == null || item.urgencia() == urgencia)
                .sorted(ORDEM_DA_LISTA)
                .toList();

        return new ListaDeCompras(
                LocalDateTime.now(),
                Paginacao.de(pageable, todos.size()),
                agruparPorCategoria(Paginas.fatiar(todos, pageable)));
    }

    @Transactional(readOnly = true)
    public ResumoDoInventario resumir() {
        Map<Urgencia, Long> contagem = itensParaRepor().stream()
                .collect(Collectors.groupingBy(ItemParaRepor::urgencia, Collectors.counting()));

        long critica = contagem.getOrDefault(Urgencia.CRITICA, 0L);
        long alta = contagem.getOrDefault(Urgencia.ALTA, 0L);
        long normal = contagem.getOrDefault(Urgencia.NORMAL, 0L);

        return new ResumoDoInventario(critica, alta, normal, critica + alta + normal);
    }

    /** O catalogo ja aplica "ativo" e "estoque minimo maior que zero" (R-01, R-02). */
    private List<ItemParaRepor> itensParaRepor() {
        return catalogo.listarItensAbaixoDoMinimo().stream()
                .map(ReposicaoService::calcular)
                .toList();
    }

    private static ItemParaRepor calcular(ItemResumo item) {
        return ItemParaRepor.calcular(
                item.identificador(), item.nome(), item.categoria(),
                item.unidadeMedida(), item.saldo(), item.estoqueMinimo());
    }

    /** A pagina ja chega ordenada, entao o {@code LinkedHashMap} preserva a sequencia. */
    private static List<GrupoPorCategoria> agruparPorCategoria(List<ItemParaRepor> itens) {
        Map<String, List<ItemParaRepor>> porCategoria = itens.stream()
                .collect(Collectors.groupingBy(ItemParaRepor::categoria, LinkedHashMap::new, Collectors.toList()));

        return porCategoria.entrySet().stream()
                .map(entrada -> new GrupoPorCategoria(entrada.getKey(), entrada.getValue()))
                .toList();
    }
}
