package com.userscrud.crud_user.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.entity.Regra;
import com.userscrud.crud_user.entity.RegraTipo;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.entity.UsuarioPerfil;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.repository.RegraRepository;
import com.userscrud.crud_user.repository.UsuarioRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class RegraServiceTest {

    @Mock
    private RegraRepository regraRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AmbienteService ambienteService;

    @InjectMocks
    private RegraService regraService;

    @Test
    void bloqueioInstitucionalImpedeReservaNoPeriodo() {
        Ambiente ambiente = ambiente();
        Usuario professor = professor("Engenharia");
        OffsetDateTime inicio = OffsetDateTime.now().plusDays(1);
        OffsetDateTime fim = inicio.plusHours(2);
        Regra regra = regra(RegraTipo.BLOQUEIO_INSTITUCIONAL, ambiente, null);

        when(regraRepository.findRegrasAtivasNoPeriodo(ambiente.getId(), inicio, fim)).thenReturn(List.of(regra));

        assertThrows(BusinessException.class, () -> regraService.validarReservaPermitida(ambiente, professor, inicio, fim));
    }

    @Test
    void exclusividadePermiteCursoAutorizado() {
        Ambiente ambiente = ambiente();
        Usuario professor = professor("Engenharia");
        OffsetDateTime inicio = OffsetDateTime.now().plusDays(1);
        OffsetDateTime fim = inicio.plusHours(2);
        Regra regra = regra(RegraTipo.EXCLUSIVIDADE, ambiente, "Engenharia");

        when(regraRepository.findRegrasAtivasNoPeriodo(ambiente.getId(), inicio, fim)).thenReturn(List.of(regra));

        assertDoesNotThrow(() -> regraService.validarReservaPermitida(ambiente, professor, inicio, fim));
    }

    @Test
    void exclusividadeBloqueiaCursoDiferente() {
        Ambiente ambiente = ambiente();
        Usuario professor = professor("Direito");
        OffsetDateTime inicio = OffsetDateTime.now().plusDays(1);
        OffsetDateTime fim = inicio.plusHours(2);
        Regra regra = regra(RegraTipo.EXCLUSIVIDADE, ambiente, "Engenharia");

        when(regraRepository.findRegrasAtivasNoPeriodo(ambiente.getId(), inicio, fim)).thenReturn(List.of(regra));

        assertThrows(BusinessException.class, () -> regraService.validarReservaPermitida(ambiente, professor, inicio, fim));
    }

    @Test
    void semRegraAtivaNoPeriodoNaoBloqueiaReserva() {
        Ambiente ambiente = ambiente();
        Usuario professor = professor("Engenharia");
        OffsetDateTime inicio = OffsetDateTime.now().plusDays(1);
        OffsetDateTime fim = inicio.plusHours(2);

        when(regraRepository.findRegrasAtivasNoPeriodo(ambiente.getId(), inicio, fim)).thenReturn(List.of());

        assertDoesNotThrow(() -> regraService.validarReservaPermitida(ambiente, professor, inicio, fim));
    }

    @Test
    void gestorNaoAcessaAmbienteDeOutroTerritorio() {
        Usuario gestor = Usuario.builder()
                .perfil(UsuarioPerfil.GESTOR)
                .territorioCampus("Campus Norte")
                .build();
        Ambiente ambiente = Ambiente.builder()
                .territorioCampus("Campus Sul")
                .build();

        assertThrows(AccessDeniedException.class, () -> regraService.validarAcessoAoAmbiente(gestor, ambiente));
    }

    private Ambiente ambiente() {
        return Ambiente.builder()
                .id(UUID.randomUUID())
                .nome("Laboratorio 1")
                .territorioCampus("Campus Norte")
                .build();
    }

    private Usuario professor(String curso) {
        return Usuario.builder()
                .perfil(UsuarioPerfil.PROFESSOR)
                .curso(curso)
                .build();
    }

    private Regra regra(RegraTipo tipo, Ambiente ambiente, String curso) {
        return Regra.builder()
                .tipo(tipo)
                .ambiente(ambiente)
                .curso(curso)
                .descricao("Regra de teste")
                .ativo(true)
                .build();
    }
}
