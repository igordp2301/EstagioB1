package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.ReservaHistorico;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaHistoricoRepository extends JpaRepository<ReservaHistorico, UUID> {
}
