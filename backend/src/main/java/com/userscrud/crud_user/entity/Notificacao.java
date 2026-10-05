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
@Table(name = "notificacao")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacao {

    @Id
    private UUID id;

    @Column(length = 80)
    private String tipo;

    @Column(length = 120)
    private String evento;

    @Column(name = "destinatario_usuario_id")
    private UUID destinatarioUsuarioId;

    @Column(name = "reserva_id")
    private UUID reservaId;

    @Column(length = 160)
    private String titulo;

    @Column(length = 500)
    private String mensagem;

    @Column(length = 40)
    private String status;

    private Integer tentativas;

    @Column(name = "enviada_em")
    private OffsetDateTime enviadaEm;

    @Column(name = "criada_em")
    private OffsetDateTime criadaEm;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = "NAO_LIDA";
        }
        if (tentativas == null) {
            tentativas = 0;
        }
        if (criadaEm == null) {
            criadaEm = OffsetDateTime.now();
        }
    }
}
