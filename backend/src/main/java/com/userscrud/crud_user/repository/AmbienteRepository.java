package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Ambiente;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AmbienteRepository extends JpaRepository<Ambiente, UUID>, JpaSpecificationExecutor<Ambiente> {
    List<Ambiente> findAllByOrderByNomeAsc();
}
