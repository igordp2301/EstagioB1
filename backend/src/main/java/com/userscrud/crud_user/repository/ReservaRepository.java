package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Reserva;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {
    List<Reserva> findByAmbienteId(UUID ambienteId);
}

