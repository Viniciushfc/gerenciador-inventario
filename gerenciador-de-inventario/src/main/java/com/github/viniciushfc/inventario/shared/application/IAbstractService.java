package com.github.viniciushfc.inventario.shared.application;

import com.github.viniciushfc.inventario.shared.domain.AbstractEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Contrato de leitura comum aos servicos de modulo.
 *
 * <p>{@code P} e a projecao que o modulo publica (um {@code record} de
 * {@code application}), nunca a entidade e nunca um DTO de {@code api} --
 * o caso de uso nao pode depender da camada de entrega.
 */
public interface IAbstractService<E extends AbstractEntity, P> {

    Page<P> listar(Pageable pageable);

    P buscarPorIdentificador(UUID identificador);

    /** Busca a entidade ou lanca {@code RecursoNaoEncontradoException}. */
    E buscarEValidar(UUID identificador);
}
