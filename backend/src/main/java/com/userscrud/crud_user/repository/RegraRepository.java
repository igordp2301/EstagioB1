package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Regra;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegraRepository extends JpaRepository<Regra, UUID>, JpaSpecificationExecutor<Regra> {

    @Query("""
            select r from Regra r
            where r.ativo = true
              and r.ambiente.id = :ambienteId
              and r.inicioEm < :fimEm
              and r.fimEm > :inicioEm
            order by r.inicioEm asc
            """)
    List<Regra> findRegrasAtivasNoPeriodo(
            @Param("ambienteId") UUID ambienteId,
            @Param("inicioEm") OffsetDateTime inicioEm,
            @Param("fimEm") OffsetDateTime fimEm
    );
}
