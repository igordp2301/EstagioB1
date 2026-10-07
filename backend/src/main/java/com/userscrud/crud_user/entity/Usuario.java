package com.userscrud.crud_user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UsuarioPerfil perfil;

    @Column(name = "territorio_campus", length = 120)
    private String territorioCampus;

    @Column(length = 120)
    private String curso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private UsuarioEstado estado;

    @PrePersist
    public void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
        ativo = true;
        criadoEm = now;
        atualizadoEm = now;
        estado = perfil == null ? UsuarioEstado.ATIVO_SEM_PERFIL : UsuarioEstado.ATIVO_COM_PERFIL;
    }

    @PreUpdate
    public void onUpdate() {
        atualizadoEm = OffsetDateTime.now();
        if (!ativo) {
            estado = UsuarioEstado.INATIVO;
        } else {
            estado = perfil == null ? UsuarioEstado.ATIVO_SEM_PERFIL : UsuarioEstado.ATIVO_COM_PERFIL;
        }
    }
}
