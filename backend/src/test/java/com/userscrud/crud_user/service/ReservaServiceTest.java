package com.userscrud.crud_user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.entity.UsuarioPerfil;
import com.userscrud.crud_user.repository.NotificacaoRepository;
import com.userscrud.crud_user.repository.ReservaHistoricoRepository;
import com.userscrud.crud_user.repository.ReservaRepository;
import com.userscrud.crud_user.repository.UsuarioRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock private ReservaRepository reservaRepository;
    @Mock private ReservaHistoricoRepository reservaHistoricoRepository;
    @Mock private NotificacaoRepository notificacaoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private AmbienteService ambienteService;
    @Mock private RegraService regraService;
    @Mock private Root<Reserva> root;
    @Mock private CriteriaQuery<?> query;
    @Mock private CriteriaBuilder builder;
    @Mock private Path<OffsetDateTime> inicioPath;
    @Mock private Path<OffsetDateTime> fimPath;
    @Captor private ArgumentCaptor<Specification<Reserva>> specificationCaptor;
    @InjectMocks private ReservaService reservaService;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @CsvSource({
        "2026-11-06T21:00:00-03:00, 2026-11-06T22:00:00-03:00, true",
        "2026-11-06T23:00:00-03:00, 2026-11-06T23:59:00-03:00, true",
        "2026-11-05T23:30:00-03:00, 2026-11-06T00:30:00-03:00, true",
        "2026-11-05T23:00:00-03:00, 2026-11-06T00:00:00-03:00, false",
        "2026-11-07T00:00:00-03:00, 2026-11-07T01:00:00-03:00, false"
    })
    void filtroPorDataConsideraDiaCompletoNoHorarioDeBrasilia(String inicio, String fim, boolean esperado) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@unifil.br", "", List.of()));
        when(usuarioRepository.findByEmailIgnoreCase("admin@unifil.br"))
                .thenReturn(Optional.of(Usuario.builder().perfil(UsuarioPerfil.ADMIN).build()));
        when(root.<OffsetDateTime>get("inicioEm")).thenReturn(inicioPath);
        when(root.<OffsetDateTime>get("fimEm")).thenReturn(fimPath);

        reservaService.listarReservas(null, null, LocalDate.of(2026, 11, 6));
        verify(reservaRepository).findAll(specificationCaptor.capture(), any(Sort.class));
        specificationCaptor.getValue().toPredicate(root, query, builder);

        ArgumentCaptor<OffsetDateTime> inicioDia = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> fimDia = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(builder).lessThan(org.mockito.ArgumentMatchers.eq(inicioPath), fimDia.capture());
        verify(builder).greaterThan(org.mockito.ArgumentMatchers.eq(fimPath), inicioDia.capture());

        assertEquals(OffsetDateTime.parse("2026-11-06T00:00:00-03:00"), inicioDia.getValue());
        assertEquals(OffsetDateTime.parse("2026-11-07T00:00:00-03:00"), fimDia.getValue());
        assertEquals(esperado, OffsetDateTime.parse(inicio).isBefore(fimDia.getValue())
                && OffsetDateTime.parse(fim).isAfter(inicioDia.getValue()));
    }
}
