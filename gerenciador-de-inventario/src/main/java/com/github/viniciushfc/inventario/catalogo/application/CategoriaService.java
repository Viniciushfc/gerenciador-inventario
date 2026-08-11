package com.github.viniciushfc.inventario.catalogo.application;

import com.github.viniciushfc.inventario.catalogo.application.port.CategoriaRepositorio;
import com.github.viniciushfc.inventario.catalogo.application.port.ItemRepositorio;
import com.github.viniciushfc.inventario.catalogo.domain.Categoria;
import com.github.viniciushfc.inventario.catalogo.domain.Normalizador;
import com.github.viniciushfc.inventario.shared.domain.RecursoNaoEncontradoException;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CategoriaService {

    private final CategoriaRepositorio categorias;
    private final ItemRepositorio itens;

    public CategoriaService(CategoriaRepositorio categorias, ItemRepositorio itens) {
        this.categorias = categorias;
        this.itens = itens;
    }

    @Transactional
    public CategoriaResumo cadastrar(DadosDaCategoria dados) {
        exigirNomeDisponivel(Normalizador.normalizar(dados.nome()));

        return CategoriaResumo.de(categorias.salvar(new Categoria(dados.nome(), dados.descricao())));
    }

    @Transactional
    public CategoriaResumo atualizar(UUID identificador, DadosDaCategoria dados) {
        Categoria categoria = buscarEValidar(identificador);
        String novoNome = Normalizador.normalizar(dados.nome());

        if (!novoNome.equals(categoria.getNomeNormalizado())) {
            exigirNomeDisponivel(novoNome);
            categoria.renomear(dados.nome());
        }
        categoria.descrever(dados.descricao());

        return CategoriaResumo.de(categorias.salvar(categoria));
    }

    /** Regra C-05: categoria com item vinculado nao e removida. */
    @Transactional
    public void remover(UUID identificador) {
        Categoria categoria = buscarEValidar(identificador);
        long vinculados = itens.contarPorCategoria(identificador);

        if (vinculados > 0) {
            throw new RegraDeNegocioException(
                    "Categoria '%s' tem %d item(ns) vinculado(s); reatribua antes de remover"
                            .formatted(categoria.getNome(), vinculados));
        }
        categorias.remover(categoria);
    }

    @Transactional(readOnly = true)
    public Page<CategoriaResumo> listar(Pageable pageable) {
        return categorias.listar(pageable).map(CategoriaResumo::de);
    }

    @Transactional(readOnly = true)
    public Categoria buscarEValidar(UUID identificador) {
        return categorias.buscarPorIdentificador(identificador)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", identificador));
    }

    private void exigirNomeDisponivel(String nomeNormalizado) {
        if (categorias.existeComNome(nomeNormalizado)) {
            throw new RegraDeNegocioException("Ja existe uma categoria com esse nome");
        }
    }
}
