package com.baozi.baozi_store.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Fidelidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = false)
    private int pontos = 0;

    /** Consentimento LGPD: pontos so acumulam se true. */
    @Column(nullable = false)
    private boolean consentimento;

    @Column(nullable = false)
    private Instant atualizadoEm;

    public Fidelidade() { }

    @PrePersist
    @PreUpdate
    void aoSalvar() {
        this.atualizadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public int getPontos() { return pontos; }
    public boolean isConsentimento() { return consentimento; }
    public Instant getAtualizadoEm() { return atualizadoEm; }

    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public void setPontos(int pontos) { this.pontos = pontos; }
    public void setConsentimento(boolean consentimento) { this.consentimento = consentimento; }
}