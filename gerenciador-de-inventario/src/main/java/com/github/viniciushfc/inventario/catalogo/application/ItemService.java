package com.github.viniciushfc.inventario.catalogo.application;

import com.github.viniciushfc.inventario.catalogo.application.port.ItemRepositorio;
import com.github.viniciushfc.inventario.catalogo.domain.Categoria;
import com.github.viniciushfc.inventario.catalogo.domain.Item;
import com.github.viniciushfc.inventario.catalogo.domain.Normalizador;
import com.github.viniciushfc.inventario.shared.application.IAbstractService;
import com.github.viniciushfc.inventario.shared.domain.RecursoNaoEncontradoException;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ItemService implements IAbstractService<Item, ItemResumo>, CatalogoApi {

    private final ItemRepositorio itens;
    private final CategoriaService categorias;

    public ItemService(ItemRepositorio itens, CategoriaService categorias) {
        this.itens = itens;
        this.categorias = categorias;
    }

    @Transactional
    public ItemResumo cadastrar(DadosDoItem dados) {
        exigirNomeDisponivel(Normalizador.normalizar(dados.nome()));
        Categoria categoria = categorias.buscarEValidar(dados.categoriaId());

        Item item = new Item(dados.nome(), categoria, dados.unidadeMedida(), dados.estoqueMinimo());

        return ItemResumo.de(itens.salvar(item));
    }

    @Transactional
    public ItemResumo atualizar(UUID identificador, DadosDoItem dados) {
        Item item = buscarEValidar(identificador);
        String novoNome = Normalizador.normalizar(dados.nome());

        if (!novoNome.equals(item.getNomeNormalizado())) {
            exigirNomeDisponivel(novoNome);
        }
        item.atualizarCadastro(dados.nome(), categorias.buscarEValidar(dados.categoriaId()),
                dados.unidadeMedida(), dados.estoqueMinimo());

        return ItemResumo.de(itens.salvar(item));
    }

    /** Regra RN-05: exclusao e logica -- movimentacoes antigas referenciam o item. */
    @Transactional
    public void inativar(UUID identificador) {
        Item item = buscarEValidar(identificador);
        item.inativar();
        itens.salvar(item);
    }

    @Transactional
    public ItemResumo reativar(UUID identificador) {
        Item item = buscarEValidar(identificador);
        item.reativar();

        return ItemResumo.de(itens.salvar(item));
    }

    @Transactional(readOnly = true)
    public Page<ItemResumo> listar(FiltroDeItens filtro, Pageable pageable) {
        return itens.listar(filtro, pageable).map(ItemResumo::de);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ItemResumo> listar(Pageable pageable) {
        return listar(new FiltroDeItens(null, null, null), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResumo buscarPorIdentificador(UUID identificador) {
        return ItemResumo.de(buscarEValidar(identificador));
    }

    @Override
    @Transactional(readOnly = true)
    public Item buscarEValidar(UUID identificador) {
        return itens.buscarPorIdentificador(identificador)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item", identificador));
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResumo buscarItem(UUID itemId) {
        return buscarPorIdentificador(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, ItemResumo> buscarItens(Collection<UUID> itemIds) {
        return itens.buscarPorIdentificadores(itemIds).stream()
                .map(ItemResumo::de)
                .collect(Collectors.toMap(ItemResumo::identificador, Function.identity()));
    }

    /**
     * O invariante do saldo e delegado a {@link Item#ajustarSaldo}; aqui so se
     * valida que o item aceita movimentacao (regra RN-06).
     */
    @Override
    @Transactional
    public ItemResumo ajustarSaldo(UUID itemId, BigDecimal delta) {
        Item item = buscarEValidar(itemId);
        item.exigirAtivo();
        item.ajustarSaldo(delta);

        return ItemResumo.de(itens.salvar(item));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemResumo> listarItensAbaixoDoMinimo() {
        return itens.listarAbaixoDoMinimo().stream().map(ItemResumo::de).toList();
    }

    private void exigirNomeDisponivel(String nomeNormalizado) {
        if (itens.existeComNome(nomeNormalizado)) {
            throw new RegraDeNegocioException("Ja existe um item com esse nome");
        }
    }
}
