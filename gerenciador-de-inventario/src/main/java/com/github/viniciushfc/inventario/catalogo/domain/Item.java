package com.github.viniciushfc.inventario.catalogo.domain;

import com.github.viniciushfc.inventario.shared.domain.AbstractEntity;
import com.github.viniciushfc.inventario.shared.domain.RegraDeNegocioException;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item")
public class Item extends AbstractEntity {

    private static final int ESCALA = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(name = "nome_normalizado", nullable = false, unique = true, length = 120)
    private String nomeNormalizado;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_medida", nullable = false, length = 20)
    private UnidadeMedida unidadeMedida;

    @Column(nullable = false, precision = 19, scale = ESCALA)
    private BigDecimal saldo;

    @Column(name = "estoque_minimo", nullable = false, precision = 19, scale = ESCALA)
    private BigDecimal estoqueMinimo;

    @Column(nullable = false)
    private boolean ativo;

    protected Item() {
    }

    public Item(String nome, Categoria categoria, UnidadeMedida unidadeMedida, BigDecimal estoqueMinimo) {
        renomear(nome);
        this.categoria = categoria;
        this.unidadeMedida = unidadeMedida;
        this.estoqueMinimo = escalar(exigirNaoNegativo(estoqueMinimo, "Estoque minimo"));
        this.saldo = escalar(BigDecimal.ZERO);
        this.ativo = true;
    }

    /**
     * O invariante "saldo nunca negativo" mora aqui, e nao no servico, para
     * valer independente de quem chama -- REST, importacao em lote, migracao.
     */
    public void ajustarSaldo(BigDecimal delta) {
        BigDecimal novoSaldo = saldo.add(delta);

        if (novoSaldo.signum() < 0) {
            throw new SaldoInsuficienteException(nome, saldo, delta.abs(), unidadeMedida);
        }
        this.saldo = escalar(novoSaldo);
    }

    /** Regra C-02: saldo so muda por movimentacao, para que o historico o explique. */
    public void atualizarCadastro(String nome, Categoria categoria,
                                  UnidadeMedida unidadeMedida, BigDecimal estoqueMinimo) {
        renomear(nome);
        this.categoria = categoria;
        this.unidadeMedida = unidadeMedida;
        this.estoqueMinimo = escalar(exigirNaoNegativo(estoqueMinimo, "Estoque minimo"));
    }

    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    public void exigirAtivo() {
        if (!ativo) {
            throw new RegraDeNegocioException(
                    "Item '%s' esta inativo e nao recebe movimentacao".formatted(nome));
        }
    }

    /** Regra C-04: estoque minimo zero e o opt-out explicito da lista de compras. */
    public boolean precisaReposicao() {
        return ativo
                && estoqueMinimo.signum() > 0
                && saldo.compareTo(estoqueMinimo) < 0;
    }

    private void renomear(String nome) {
        this.nome = nome.trim();
        this.nomeNormalizado = Normalizador.normalizar(nome);
    }

    private static BigDecimal exigirNaoNegativo(BigDecimal valor, String campo) {
        if (valor.signum() < 0) {
            throw new RegraDeNegocioException("%s nao pode ser negativo".formatted(campo));
        }
        return valor;
    }

    private static BigDecimal escalar(BigDecimal valor) {
        return valor.setScale(ESCALA, java.math.RoundingMode.HALF_UP);
    }

    public String getNome() {
        return nome;
    }

    public String getNomeNormalizado() {
        return nomeNormalizado;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
