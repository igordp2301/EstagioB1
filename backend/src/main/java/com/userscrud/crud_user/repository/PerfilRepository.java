package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Perfil;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, UUID> {
    Optional<Perfil> findByNomeIgnoreCase(String nome);
}

