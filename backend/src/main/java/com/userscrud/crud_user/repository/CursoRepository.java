package com.userscrud.crud_user.repository;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CursoRepository {

    private final JdbcClient jdbc;

    public List<String> listarNomes() {
        return jdbc.sql("SELECT nome FROM curso ORDER BY lower(nome)").query(String.class).list();
    }

    public boolean inserirSeNovo(String nome) {
        return jdbc.sql("INSERT INTO curso (nome) VALUES (:nome) ON CONFLICT DO NOTHING")
                .param("nome", nome)
                .update() == 1;
    }

    public String buscarNomeCadastrado(String nome) {
        return jdbc.sql("SELECT nome FROM curso WHERE lower(btrim(nome)) = lower(:nome)")
                .param("nome", nome)
                .query(String.class)
                .single();
    }
}
