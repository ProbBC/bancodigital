package com.bancodigital.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long criarConta(String nome, String saldo) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", nome);
        body.put("saldoInicial", saldo);
        String resposta = mockMvc.perform(post("/contas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta).get("id").asLong();
    }

    private String corpoTransferencia(long origem, long destino, String valor) {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("contaOrigemId", origem);
        body.put("contaDestinoId", destino);
        body.put("valor", valor);
        return body.toString();
    }

    @Test
    void deveTransferirEAtualizarSaldos() throws Exception {
        long origem = criarConta("Origem", "1000.00");
        long destino = criarConta("Destino", "200.00");

        mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoTransferencia(origem, destino, "300.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor", is(300.00)));

        mockMvc.perform(get("/contas/{id}", origem))
                .andExpect(jsonPath("$.saldo", is(700.00)));
        mockMvc.perform(get("/contas/{id}", destino))
                .andExpect(jsonPath("$.saldo", is(500.00)));
    }

    @Test
    void mesmaChaveNaoDuplicaTransferencia() throws Exception {
        long origem = criarConta("Origem Idem", "1000.00");
        long destino = criarConta("Destino Idem", "0.00");
        String chave = UUID.randomUUID().toString();
        String corpo = corpoTransferencia(origem, destino, "100.00");

        String primeira = mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", chave)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long idPrimeira = objectMapper.readTree(primeira).get("id").asLong();

        // Reenvio com a mesma chave
        mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", chave)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is((int) idPrimeira)));

        // Saldo debitado uma única vez
        mockMvc.perform(get("/contas/{id}", origem))
                .andExpect(jsonPath("$.saldo", is(900.00)));
        mockMvc.perform(get("/contas/{id}", destino))
                .andExpect(jsonPath("$.saldo", is(100.00)));
    }

    @Test
    void deveRetornar400QuandoFaltaIdempotencyKey() throws Exception {
        long origem = criarConta("Origem SemKey", "100.00");
        long destino = criarConta("Destino SemKey", "0.00");

        mockMvc.perform(post("/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoTransferencia(origem, destino, "10.00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar422QuandoSaldoInsuficiente() throws Exception {
        long origem = criarConta("Origem Pobre", "50.00");
        long destino = criarConta("Destino", "0.00");

        mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoTransferencia(origem, destino, "100.00")))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void deveRetornar400QuandoMesmaConta() throws Exception {
        long conta = criarConta("Unica", "100.00");

        mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoTransferencia(conta, conta, "10.00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404QuandoContaNaoExiste() throws Exception {
        long origem = criarConta("Origem", "100.00");

        mockMvc.perform(post("/transferencias")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoTransferencia(origem, 999999L, "10.00")))
                .andExpect(status().isNotFound());
    }
}
