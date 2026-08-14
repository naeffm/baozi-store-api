package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.FidelidadeRequest;
import com.baozi.baozi_store.dto.FidelidadeResponse;
import com.baozi.baozi_store.exception.BusinessException;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Fidelidade;
import com.baozi.baozi_store.model.Usuario;
import com.baozi.baozi_store.repository.FidelidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class FidelidadeService {

    private final FidelidadeRepository repository;
    private final UsuarioService usuarioService;

    public FidelidadeService(FidelidadeRepository repository, UsuarioService usuarioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public FidelidadeResponse aderir(FidelidadeRequest req) {
        if (repository.existsByUsuarioId(req.usuarioId())) {
            throw new BusinessException("Usuario id " + req.usuarioId() + " ja participa da fidelidade.");
        }
        Usuario usuario = usuarioService.buscarEntidade(req.usuarioId());
        Fidelidade f = new Fidelidade();
        f.setUsuario(usuario);
        f.setPontos(0);
        f.setConsentimento(req.consentimento());
        return toResponse(repository.save(f));
    }

    @Transactional(readOnly = true)
    public FidelidadeResponse buscarPorUsuario(Long usuarioId) {
        Fidelidade f = repository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fidelidade do usuario id " + usuarioId + " nao encontrada"));
        return toResponse(f);
    }

    /** Atualiza o consentimento */
    @Transactional
    public FidelidadeResponse atualizarConsentimento(Long id, boolean consentimento) {
        Fidelidade f = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fidelidade", id));
        f.setConsentimento(consentimento);
        return toResponse(repository.save(f));
    }

    /**
     * acumula pontos ao aprovar um pagamento. So acumula se o usuario aderiu
     * e tem consentimento ativo (LGPD). 1 ponto por real inteiro. Silencioso se nao houver adesao.
     */
    @Transactional
    public void acumularPontos(Long usuarioId, BigDecimal valor) {
        repository.findByUsuarioId(usuarioId).ifPresent(f -> {
            if (f.isConsentimento()) {
                f.setPontos(f.getPontos() + valor.intValue());
                repository.save(f);
            }
        });
    }

    private FidelidadeResponse toResponse(Fidelidade f) {
        return new FidelidadeResponse(f.getId(), f.getUsuario().getId(), f.getUsuario().getNome(),
                f.getPontos(), f.isConsentimento(), f.getAtualizadoEm());
    }
}