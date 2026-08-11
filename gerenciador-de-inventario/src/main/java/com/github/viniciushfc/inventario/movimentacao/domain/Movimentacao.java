package com.github.viniciushfc.inventario.movimentacao.domain;

import com.github.viniciushfc.inventario.shared.domain.AbstractEntity;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Um fato do livro-caixa: imutavel depois de registrado (RN-01). Correcao se
 * faz por movimentacao inversa, nunca por edicao.
 *
 * <p>{@code itemId} e UUID, e nao {@code @ManyToOne Item}: relacionamento JPA
 * entre modulos amarraria os dois no mesmo schema e tornaria a fronteira
 * logica decorativa. A integridade e validada no caso de uso, via CatalogoApi.
 */
@Entity
@Table(name = "movimentacao")
public class Movimentacao extends AbstractEntity {

    private static final int ESCALA = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", nullable = false, updatable = false)
    private UUID itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private TipoMovimentacao tipo;

    @Column(nullable = false, updatable = false, precision = 19, scale = ESCALA)
    private BigDecimal quantidade;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    @Column(length = 255, updatable = false)
    private String observacao;

    protected Movimentacao() {
    }

    public Movimentacao(UUID itemId, TipoMovimentacao tipo, BigDecimal quantidade,
                        LocalDateTime dataHora, String observacao) {
        this.itemId = itemId;
        this.tipo = tipo;
        this.quantidade = exigirPositiva(quantidade);
        this.dataHora = exigirNaoFutura(dataHora == null ? LocalDateTime.now() : dataHora);
        this.observacao = observacao;
    }

    /** O delta assinado que o saldo do item deve receber. */
    public BigDecimal deltaDeSaldo() {
        return tipo.aplicarA(quantidade);
    }

    /** Regra M-02: o sentido esta no tipo; quantidade zero nao e fato, e ruido. */
    private static BigDecimal exigirPositiva(BigDecimal quantidade) {
        if (quantidade.signum() <= 0) {
            throw new RegraDeNegocioException("Quantidade deve ser maior que zero");
        }
        return quantidade.setScale(ESCALA, RoundingMode.HALF_UP);
    }

    /** Regra M-05: registra-se o que aconteceu, nao o que se planeja. */
    private static LocalDateTime exigirNaoFutura(LocalDateTime dataHora) {
        if (dataHora.isAfter(LocalDateTime.now())) {
            throw new RegraDeNegocioException("Data da movimentacao nao pode estar no futuro");
        }
        return dataHora;
    }

    public UUID getItemId() {
        return itemId;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getObservacao() {
        return observacao;
    }
}
