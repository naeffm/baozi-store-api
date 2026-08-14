package com.baozi.baozi_store.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Relacao 1:1: cada pedido tem no maximo um pagamento. */
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoPagamento metodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    /** Referencia "do gateway" (simulada). */
    @Column(nullable = false)
    private String referencia;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm;

    public Pagamento() { }

    @PrePersist
    void aoCriar() {
        if (criadoEm == null) {
            criadoEm = Instant.now();
        }
    }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public MetodoPagamento getMetodo() { return metodo; }
    public StatusPagamento getStatus() { return status; }
    public BigDecimal getValor() { return valor; }
    public String getReferencia() { return referencia; }
    public Instant getCriadoEm() { return criadoEm; }

    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public void setMetodo(MetodoPagamento metodo) { this.metodo = metodo; }
    public void setStatus(StatusPagamento status) { this.status = status; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
}