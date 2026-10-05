package com.userscrud.crud_user.repository;

import com.userscrud.crud_user.entity.Usuario;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID>, JpaSpecificationExecutor<Usuario> {
    List<Usuario> findAllByOrderByNomeAsc();
    List<Usuario> findByPerfilAndAtivoTrue(com.userscrud.crud_user.entity.UsuarioPerfil perfil);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
