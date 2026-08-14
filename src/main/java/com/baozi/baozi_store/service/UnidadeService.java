package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.UnidadeRequest;
import com.baozi.baozi_store.dto.UnidadeResponse;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Unidade;
import com.baozi.baozi_store.repository.UnidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UnidadeService {

    private final UnidadeRepository repository;

    public UnidadeService(UnidadeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<UnidadeResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UnidadeResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public UnidadeResponse criar(UnidadeRequest req) {
        Unidade u = new Unidade();
        u.setNome(req.nome());
        u.setEndereco(req.endereco());
        u.setAtivo(req.ativo() == null || req.ativo());
        return toResponse(repository.save(u));
    }

    @Transactional
    public UnidadeResponse atualizar(Long id, UnidadeRequest req) {
        Unidade u = buscarEntidade(id);
        u.setNome(req.nome());
        u.setEndereco(req.endereco());
        if (req.ativo() != null) {
            u.setAtivo(req.ativo());
        }
        return toResponse(repository.save(u));
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Unidade", id);
        }
        repository.deleteById(id);
    }

    Unidade buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unidade", id));
    }

    private UnidadeResponse toResponse(Unidade u) {
        return new UnidadeResponse(u.getId(), u.getNome(), u.getEndereco(), u.isAtivo());
    }
}
