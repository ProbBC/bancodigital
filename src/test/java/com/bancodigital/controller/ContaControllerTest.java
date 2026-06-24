package com.bancodigital.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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

    private String token;

    @BeforeEach
    void autenticar() throws Exception {
        String email = "conta-" + UUID.randomUUID() + "@email.com";
        ObjectNode registro = objectMapper.createObjectNode();
        registro.put("nome", "Titular");
        registro.put("email", email);
        registro.put("senha", "senha123");
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro.toString()))
                .andExpect(status().isCreated());

        ObjectNode login = objectMapper.createObjectNode();
        login.put("email", email);
        login.put("senha", "senha123");
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login.toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        this.token = objectMapper.readTree(resposta).get("token").asText();
    }

    private String bearer() {
        return "Bearer " + token;
    }

    @Test
    void deveCadastrarEConsultarConta() throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", "Conta Corrente");
        body.put("saldoInicial", "1000.00");

        String resposta = mockMvc.perform(post("/contas")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome", is("Conta Corrente")))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(resposta).get("id").asLong();

        mockMvc.perform(get("/contas/{id}", id)
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Conta Corrente")));
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/contas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar400QuandoSaldoNegativo() throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", "Conta Invalida");
        body.put("saldoInicial", "-10.00");

        mockMvc.perform(post("/contas")
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.saldoInicial").exists());
    }

    @Test
    void deveRetornar404QuandoContaNaoExiste() throws Exception {
        mockMvc.perform(get("/contas/{id}", 999999)
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound());
    }
}
