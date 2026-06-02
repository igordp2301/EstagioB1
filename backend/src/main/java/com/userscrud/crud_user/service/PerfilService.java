package com.userscrud.crud_user.service;

import com.userscrud.crud_user.entity.Perfil;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.PerfilRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final PerfilRepository perfilRepository;

    @Transactional(readOnly = true)
    public List<Perfil> findPerfis() {
        return perfilRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Perfil findById(UUID id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil com id " + id + " nao encontrado."));
    }
}

