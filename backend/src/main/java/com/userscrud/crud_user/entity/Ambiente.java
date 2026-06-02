package com.userscrud.crud_user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ambiente")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ambiente {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 80)
    private String tipo;

    @Column(nullable = false)
    private Integer capacidade;

    @Column(name = "territorio_campus", length = 120)
    private String territorioCampus;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "ambiente_recurso",
            joinColumns = @JoinColumn(name = "ambiente_id"),
            inverseJoinColumns = @JoinColumn(name = "recurso_id")
    )
    @Builder.Default
    private Set<Recurso> recursos = new LinkedHashSet<>();

    @Column(nullable = false)
    private boolean ativo;

    @Column(length = 500)
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AmbienteEstado estado;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        ativo = true;
        estado = AmbienteEstado.DISPONIVEL;
    }

    @PreUpdate
    public void onUpdate() {
        estado = ativo ? AmbienteEstado.DISPONIVEL : AmbienteEstado.INATIVO;
    }
}
