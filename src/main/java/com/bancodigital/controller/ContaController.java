package com.bancodigital.controller;

import com.bancodigital.dto.ContaResponse;
import com.bancodigital.dto.CriarContaRequest;
import com.bancodigital.security.UsuarioAutenticado;
import com.bancodigital.service.ContaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contas")
@Tag(name = "Contas", description = "Cadastro e consulta de contas do usuário autenticado")
@SecurityRequirement(name = "bearer-jwt")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @PostMapping
    @Operation(summary = "Cadastrar conta", description = "Cria uma nova conta para o usuário autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conta criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content)
    })
    public ResponseEntity<ContaResponse> cadastrar(
            @AuthenticationPrincipal UsuarioAutenticado autenticado,
            @Valid @RequestBody CriarContaRequest request) {
        ContaResponse conta = contaService.criar(request, autenticado.getUsuario());
        URI local = URI.create("/contas/" + conta.id());
        return ResponseEntity.created(local).body(conta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar conta", description = "Busca uma conta do usuário autenticado pelo identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta encontrada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada", content = @Content)
    })
    public ResponseEntity<ContaResponse> buscarPorId(
            @AuthenticationPrincipal UsuarioAutenticado autenticado,
            @PathVariable Long id) {
        return ResponseEntity.ok(contaService.buscarDoUsuario(id, autenticado.getId()));
    }

    @GetMapping
    @Operation(summary = "Listar contas", description = "Lista as contas do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Lista de contas")
    public ResponseEntity<List<ContaResponse>> listar(
            @AuthenticationPrincipal UsuarioAutenticado autenticado) {
        return ResponseEntity.ok(contaService.listarDoUsuario(autenticado.getId()));
    }
}
