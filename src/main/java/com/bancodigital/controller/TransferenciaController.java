package com.bancodigital.controller;

import com.bancodigital.dto.TransferenciaRequest;
import com.bancodigital.dto.TransferenciaResponse;
import com.bancodigital.security.UsuarioAutenticado;
import com.bancodigital.service.TransferenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transferencias")
@Tag(name = "Transferências", description = "Transferência de valores entre contas")
@SecurityRequirement(name = "bearer-jwt")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    public TransferenciaController(TransferenciaService transferenciaService) {
        this.transferenciaService = transferenciaService;
    }

    @PostMapping
    @Operation(summary = "Transferir valor", description = "Transfere um valor da conta de origem para a de destino")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transferência concluída"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou header ausente", content = @Content),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada", content = @Content),
            @ApiResponse(responseCode = "422", description = "Saldo insuficiente", content = @Content)
    })
    public ResponseEntity<TransferenciaResponse> transferir(
            @AuthenticationPrincipal UsuarioAutenticado autenticado,
            @Parameter(description = "Chave de idempotência única da operação", required = true, example = "a1b2c3d4-...")
            @RequestHeader("Idempotency-Key") String chaveIdempotencia,
            @Valid @RequestBody TransferenciaRequest request) {
        TransferenciaResponse transferencia =
                transferenciaService.transferir(request, chaveIdempotencia, autenticado.getId());
        URI local = URI.create("/transferencias/" + transferencia.id());
        return ResponseEntity.created(local).body(transferencia);
    }
}
