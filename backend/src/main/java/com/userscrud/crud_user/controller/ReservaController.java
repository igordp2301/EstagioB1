package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.CancelarReservaRequest;
import com.userscrud.crud_user.dto.request.ReprovarReservaRequest;
import com.userscrud.crud_user.dto.request.ReservaRequest;
import com.userscrud.crud_user.dto.response.ReservaResponse;
import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.entity.ReservaStatus;
import com.userscrud.crud_user.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR', 'PROFESSOR')")
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping
    @Operation(summary = "listarReservas")
    public List<ReservaResponse> listarReservas(
            @RequestParam(required = false) ReservaStatus status,
            @RequestParam(required = false) UUID ambienteId,
            @RequestParam(required = false) LocalDate data
    ) {
        return reservaService.listarReservas(status, ambienteId, data).stream().map(ReservaResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "visualizarReserva")
    public ReservaResponse visualizarReserva(@PathVariable UUID id) {
        return ReservaResponse.from(reservaService.visualizarReserva(id));
    }

    @PostMapping
    @Operation(summary = "solicitarReserva")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<ReservaResponse> solicitarReserva(@Valid @RequestBody ReservaRequest request) {
        Reserva created = reservaService.solicitarReserva(request);
        return ResponseEntity.created(URI.create("/api/reservas/" + created.getId())).body(ReservaResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "editarReserva")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ReservaResponse editarReserva(@PathVariable UUID id, @Valid @RequestBody ReservaRequest request) {
        return ReservaResponse.from(reservaService.editarReserva(id, request));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "cancelarReserva")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ReservaResponse cancelarReserva(@PathVariable UUID id, @RequestBody(required = false) CancelarReservaRequest request) {
        return ReservaResponse.from(reservaService.cancelarReserva(id, request == null ? null : request.motivo()));
    }

    @PatchMapping("/{id}/aprovar")
    @Operation(summary = "aprovarReserva")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public ReservaResponse aprovarReserva(@PathVariable UUID id) {
        return ReservaResponse.from(reservaService.aprovarReserva(id));
    }

    @PatchMapping("/{id}/reprovar")
    @Operation(summary = "reprovarReserva")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public ReservaResponse reprovarReserva(@PathVariable UUID id, @Valid @RequestBody ReprovarReservaRequest request) {
        return ReservaResponse.from(reservaService.reprovarReserva(id, request.justificativa()));
    }
}
