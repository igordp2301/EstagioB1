package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Notificacao;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface NotificacaoRepository extends JpaRepository<Notificacao, UUID> {

	List<Notificacao> findByDestinatarioUsuarioIdAndStatusOrderByCriadaEmDesc(UUID destinatarioUsuarioId, String status);

	List<Notificacao> findByDestinatarioUsuarioIdOrderByCriadaEmDesc(UUID destinatarioUsuarioId);

	@Modifying
	@Transactional
	@Query("UPDATE Notificacao n SET n.status = 'LIDA' WHERE n.reservaId = :reservaId AND n.evento = 'RESERVA_PENDENTE' AND n.status = 'NAO_LIDA'")
	int marcarAlertaPendenteComoLido(@Param("reservaId") UUID reservaId);

	@Modifying
	@Transactional
	@Query("UPDATE Notificacao n SET n.status = 'LIDA' WHERE n.destinatarioUsuarioId = :usuarioId AND n.status = 'NAO_LIDA'")
	int marcarComoLidas(@Param("usuarioId") UUID usuarioId);
}
