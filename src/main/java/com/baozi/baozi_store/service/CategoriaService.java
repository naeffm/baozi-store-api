package com.baozi.baozi_store.service;

import com.baozi.baozi_store.dto.CategoriaRequest;
import com.baozi.baozi_store.dto.CategoriaResponse;
import com.baozi.baozi_store.exception.ResourceNotFoundException;
import com.baozi.baozi_store.model.Categoria;
import com.baozi.baozi_store.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest req) {
        Categoria categoria = new Categoria(req.nome());
        return toResponse(repository.save(categoria));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest req) {
        Categoria categoria = buscarEntidade(id);
        categoria.setNome(req.nome());
        return toResponse(repository.save(categoria));
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria", id);
        }
        repository.deleteById(id);
    }


    Categoria buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    private CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome());
    }
}
