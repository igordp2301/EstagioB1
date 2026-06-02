package com.userscrud.crud_user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "regra")
@Getter
@Setter
public class Regra {

    @Id
    private UUID id;

    @Column(length = 80)
    private String tipo;

    @Column(name = "ambiente_id")
    private UUID ambienteId;

    @Column(length = 500)
    private String descricao;

    @Column(name = "inicio_em")
    private OffsetDateTime inicioEm;

    @Column(name = "fim_em")
    private OffsetDateTime fimEm;
    private Boolean ativo;
}
