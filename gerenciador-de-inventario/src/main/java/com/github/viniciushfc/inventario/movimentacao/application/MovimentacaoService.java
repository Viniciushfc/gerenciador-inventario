package com.github.viniciushfc.inventario.movimentacao.application;

import com.github.viniciushfc.inventario.catalogo.application.CatalogoApi;
import com.github.viniciushfc.inventario.catalogo.application.ItemResumo;
import com.github.viniciushfc.inventario.movimentacao.application.port.MovimentacaoRepositorio;
import com.github.viniciushfc.inventario.movimentacao.domain.Movimentacao;
import com.github.viniciushfc.inventario.shared.application.Paginacao;
import com.github.viniciushfc.inventario.shared.application.Paginas;
import com.github.viniciushfc.inventario.shared.domain.RecursoNaoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepositorio movimentacoes;
    private final CatalogoApi catalogo;

    public MovimentacaoService(MovimentacaoRepositorio movimentacoes, CatalogoApi catalogo) {
        this.movimentacoes = movimentacoes;
        this.catalogo = catalogo;
    }

    /**
     * Registro e ajuste de saldo em uma unica transacao (RN-04).
     *
     * <p>O saldo e ajustado <em>antes</em> de persistir o registro: se a saida
     * for maior que o saldo, a transacao aborta sem deixar registro orfao.
     */
    @Transactional
    public MovimentacaoResumo registrar(RegistroDeMovimentacao registro) {
        Movimentacao movimentacao = new Movimentacao(
                registro.itemId(), registro.tipo(), registro.quantidade(),
                registro.dataHora(), registro.observacao());

        ItemResumo item = catalogo.ajustarSaldo(registro.itemId(), movimentacao.deltaDeSaldo());

        return MovimentacaoResumo.de(movimentacoes.salvar(movimentacao), item.nome(), item.saldo());
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoResumo> listar(FiltroDeMovimentacoes filtro, Pageable pageable) {
        Page<Movimentacao> pagina = movimentacoes.listar(filtro, pageable);
        Map<UUID, ItemResumo> itens = catalogo.buscarItens(
                pagina.stream().map(Movimentacao::getItemId).distinct().toList());

        return pagina.map(movimentacao -> MovimentacaoResumo.de(
                movimentacao, nomeDe(itens.get(movimentacao.getItemId())), null));
    }

    @Transactional(readOnly = true)
    public MovimentacaoResumo buscarPorIdentificador(UUID identificador) {
        Movimentacao movimentacao = movimentacoes.buscarPorIdentificador(identificador)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Movimentacao", identificador));

        return MovimentacaoResumo.de(movimentacao, nomeDoItem(movimentacao), null);
    }

    /**
     * O saldo acumulado de uma linha depende de todas as anteriores, entao o
     * historico do item e percorrido inteiro e so depois fatiado. A paginacao
     * aqui limita o tamanho da resposta, nao o trabalho da consulta -- ver D-05.
     */
    @Transactional(readOnly = true)
    public Extrato consultarExtrato(UUID itemId, Pageable pageable) {
        ItemResumo item = catalogo.buscarItem(itemId);
        BigDecimal acumulado = BigDecimal.ZERO;
        List<LinhaDoExtrato> todasAsLinhas = new ArrayList<>();

        for (Movimentacao movimentacao : movimentacoes.historicoDoItem(itemId)) {
            acumulado = acumulado.add(movimentacao.deltaDeSaldo());
            todasAsLinhas.add(new LinhaDoExtrato(
                    movimentacao.getDataHora(),
                    movimentacao.getTipo(),
                    movimentacao.getQuantidade(),
                    acumulado,
                    movimentacao.getObservacao()));
        }

        return new Extrato(itemId, item.nome(), item.saldo(),
                Paginacao.de(pageable, todasAsLinhas.size()),
                Paginas.fatiar(todasAsLinhas, pageable));
    }

    private String nomeDoItem(Movimentacao movimentacao) {
        return catalogo.buscarItem(movimentacao.getItemId()).nome();
    }

    /** Item inexistente nao deve derrubar a listagem do historico. */
    private String nomeDe(ItemResumo item) {
        return item == null ? "(item removido)" : item.nome();
    }
}
