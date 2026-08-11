package com.github.viniciushfc.inventario.catalogo.application.port;

import com.github.viniciushfc.inventario.catalogo.application.FiltroDeItens;
import com.github.viniciushfc.inventario.catalogo.domain.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port. A implementacao JPA vive em {@code infrastructure}. */
public interface ItemRepositorio {

    Item salvar(Item item);

    Optional<Item> buscarPorIdentificador(UUID identificador);

    List<Item> buscarPorIdentificadores(Collection<UUID> identificadores);

    Page<Item> listar(FiltroDeItens filtro, Pageable pageable);

    List<Item> listarAbaixoDoMinimo();

    boolean existeComNome(String nomeNormalizado);

    long contarPorCategoria(UUID categoriaIdentificador);
}
