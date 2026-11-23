package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Recurso;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RecursoRepository extends JpaRepository<Recurso, UUID> {
    List<Recurso> findAllByOrderByNomeAsc();

    @Query(value = """
            SELECT EXISTS (
                SELECT 1 FROM recurso
                WHERE lower(btrim(nome)) = lower(:nome) AND id IS DISTINCT FROM :idIgnorado
            )
            """, nativeQuery = true)
    boolean existeComNome(String nome, UUID idIgnorado);
}
