package com.tecnotecido.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(name = "tecidos")
public class Tecido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "O tipo é obrigatório.")
    @Size(max = 100, message = "O tipo deve ter no máximo 100 caracteres.")
    @Column(name = "tipo", nullable = false, length = 100)
    private String tipo;

    @Size(max = 50, message = "A cor deve ter no máximo 50 caracteres.")
    @Column(name = "cor", length = 50)
    private String cor;

    @NotNull(message = "Informe a quantidade em metros.")
    @PositiveOrZero(message = "A quantidade não pode ser negativa.")
    @Column(name = "quantidade", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    @NotNull(message = "Informe o preço por metro.")
    @PositiveOrZero(message = "O preço não pode ser negativo.")
    @Column(name = "preco_por_metro", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoPorMetro;

    @NotNull(message = "Informe o estoque mínimo.")
    @PositiveOrZero(message = "O estoque mínimo não pode ser negativo.")
    @Column(name = "estoque_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal estoqueMinimo;

    public Tecido() {
    }

    public Tecido(String nome, String tipo, String cor, String quantidade, String precoPorMetro, String estoqueMinimo) {
        this.nome = nome;
        this.tipo = tipo;
        this.cor = cor;
        this.quantidade = new BigDecimal(quantidade);
        this.precoPorMetro = new BigDecimal(precoPorMetro);
        this.estoqueMinimo = new BigDecimal(estoqueMinimo);
    }

    /** Estoque baixo: quantidade disponível menor ou igual ao estoque mínimo. */
    public boolean isEstoqueBaixo() {
        if (quantidade == null || estoqueMinimo == null) {
            return false;
        }
        return quantidade.compareTo(estoqueMinimo) <= 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoPorMetro() { return precoPorMetro; }
    public void setPrecoPorMetro(BigDecimal precoPorMetro) { this.precoPorMetro = precoPorMetro; }

    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(BigDecimal estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
}
