package com.userscrud.crud_user.service;

import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.repository.CursoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    @Transactional(readOnly = true)
    public List<String> listarNomes() {
        return cursoRepository.listarNomes();
    }

    @Transactional
    public String cadastrar(String nome) {
        String nomeLimpo = nome.trim();
        if (!cursoRepository.inserirSeNovo(nomeLimpo)) {
            throw new BusinessException("Já existe um curso cadastrado com este nome.");
        }
        return nomeLimpo;
    }

    @Transactional
    public String vincularPorNome(String nome) {
        if (!StringUtils.hasText(nome)) {
            return null;
        }
        String nomeLimpo = nome.trim();
        if (cursoRepository.inserirSeNovo(nomeLimpo)) {
            return nomeLimpo;
        }
        return cursoRepository.buscarNomeCadastrado(nomeLimpo);
    }
}
