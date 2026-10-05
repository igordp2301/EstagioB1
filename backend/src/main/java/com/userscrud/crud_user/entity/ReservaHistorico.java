package com.userscrud.crud_user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reserva_historico")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaHistorico {

    @Id
    private UUID id;

    @Column(name = "reserva_id")
    private UUID reservaId;

    @Column(length = 80)
    private String acao;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "data_hora")
    private OffsetDateTime dataHora;

    @Column(length = 500)
    private String descricao;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (dataHora == null) {
            dataHora = OffsetDateTime.now();
        }
    }
}
