package com.bancodigital.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
class ContaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCadastrarEConsultarConta() throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", "Maria Silva");
        body.put("saldoInicial", "1000.00");

        String resposta = mockMvc.perform(post("/contas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome", is("Maria Silva")))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(resposta).get("id").asLong();

        mockMvc.perform(get("/contas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Maria Silva")));
    }

    @Test
    void deveRetornar400QuandoSaldoNegativo() throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", "Conta Invalida");
        body.put("saldoInicial", "-10.00");

        mockMvc.perform(post("/contas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.saldoInicial").exists());
    }

    @Test
    void deveRetornar404QuandoContaNaoExiste() throws Exception {
        mockMvc.perform(get("/contas/{id}", 999999))
                .andExpect(status().isNotFound());
    }
}
