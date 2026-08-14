package com.baozi.baozi_store.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Promocao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPromocao tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(nullable = false)
    private LocalDate inicio;

    @Column(nullable = false)
    private LocalDate fim;

    @Column(nullable = false)
    private boolean ativo = true;

    public Promocao() { }

    public Long getId() { return id; }
    public String getDescricao() { return descricao; }
    public TipoPromocao getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public Categoria getCategoria() { return categoria; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
    public boolean isAtivo() { return ativo; }

    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setTipo(TipoPromocao tipo) { this.tipo = tipo; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public void setFim(LocalDate fim) { this.fim = fim; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}