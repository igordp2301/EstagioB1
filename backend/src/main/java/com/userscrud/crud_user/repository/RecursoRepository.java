package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Recurso;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecursoRepository extends JpaRepository<Recurso, UUID> {
    List<Recurso> findAllByOrderByNomeAsc();
    Optional<Recurso> findByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, UUID id);
}
