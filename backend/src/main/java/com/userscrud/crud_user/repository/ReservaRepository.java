package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.entity.ReservaStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;

public interface ReservaRepository extends JpaRepository<Reserva, UUID>, JpaSpecificationExecutor<Reserva> {
    List<Reserva> findByAmbienteId(UUID ambienteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select r from Reserva r
            where r.ambiente.id = :ambienteId
              and r.status in :statuses
              and (:ignoredReservaId is null or r.id <> :ignoredReservaId)
              and r.inicioEm < :fimEm
              and r.fimEm > :inicioEm
            """)
    List<Reserva> findReservasConflitantes(
            @Param("ambienteId") UUID ambienteId,
            @Param("inicioEm") OffsetDateTime inicioEm,
            @Param("fimEm") OffsetDateTime fimEm,
            @Param("statuses") List<ReservaStatus> statuses,
            @Param("ignoredReservaId") UUID ignoredReservaId
    );
}
