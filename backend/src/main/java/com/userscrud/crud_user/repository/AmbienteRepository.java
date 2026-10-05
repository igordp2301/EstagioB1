package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Ambiente;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AmbienteRepository extends JpaRepository<Ambiente, UUID>, JpaSpecificationExecutor<Ambiente> {
    List<Ambiente> findAllByOrderByNomeAsc();

    @Query("select count(a) > 0 from Ambiente a where lower(a.nome) = lower(:nome) and (:id is null or a.id <> :id)")
    boolean existsDuplicate(@Param("nome") String nome, @Param("id") UUID id);
}
