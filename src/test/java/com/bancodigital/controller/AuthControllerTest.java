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
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registrar(String nome, String email, String senha) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("nome", nome);
        body.put("email", email);
        body.put("senha", senha);
        return body.toString();
    }

    private String credenciais(String email, String senha) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("email", email);
        body.put("senha", senha);
        return body.toString();
    }

    private String token(String email, String senha) throws Exception {
        String resposta = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(resposta).get("token").asText();
    }

    @Test
    void deveRegistrarERetornarUsuarioSemSenha() throws Exception {
        String email = "novo-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrar("Maria", email, "senha123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email", is(email)))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveRetornar409QuandoEmailDuplicado() throws Exception {
        String email = "dup-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrar("Maria", email, "senha123")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrar("Outra", email, "senha123")))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAutenticarERetornarToken() throws Exception {
        String email = "login-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrar("Maria", email, "senha123")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(email, "senha123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipo", is("Bearer")));
    }

    @Test
    void deveRetornar401QuandoSenhaIncorreta() throws Exception {
        String email = "senhaerrada-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrar("Maria", email, "senha123")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(email, "senhaIncorreta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioNaoEnxergaContaDeOutro() throws Exception {
        String emailA = "userA-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                .content(registrar("A", emailA, "senha123"))).andExpect(status().isCreated());
        String tokenA = token(emailA, "senha123");

        ObjectNode conta = objectMapper.createObjectNode();
        conta.put("nome", "Conta de A");
        conta.put("saldoInicial", "500.00");
        String respostaConta = mockMvc.perform(post("/contas")
                        .header("Authorization", tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conta.toString()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long contaA = objectMapper.readTree(respostaConta).get("id").asLong();

        String emailB = "userB-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                .content(registrar("B", emailB, "senha123"))).andExpect(status().isCreated());
        String tokenB = token(emailB, "senha123");

        mockMvc.perform(get("/contas/{id}", contaA).header("Authorization", tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/contas").header("Authorization", tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(0)));
    }

    @Test
    void usuarioNaoTransfereDeContaDeOutro() throws Exception {
        String emailA = "ownerA-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                .content(registrar("A", emailA, "senha123"))).andExpect(status().isCreated());
        String tokenA = token(emailA, "senha123");

        ObjectNode contaJson = objectMapper.createObjectNode();
        contaJson.put("nome", "Conta de A");
        contaJson.put("saldoInicial", "500.00");
        String respA = mockMvc.perform(post("/contas").header("Authorization", tokenA)
                        .contentType(MediaType.APPLICATION_JSON).content(contaJson.toString()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long contaA = objectMapper.readTree(respA).get("id").asLong();

        String emailB = "ownerB-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/auth/registrar").contentType(MediaType.APPLICATION_JSON)
                .content(registrar("B", emailB, "senha123"))).andExpect(status().isCreated());
        String tokenB = token(emailB, "senha123");

        ObjectNode contaBJson = objectMapper.createObjectNode();
        contaBJson.put("nome", "Conta de B");
        contaBJson.put("saldoInicial", "0.00");
        String respB = mockMvc.perform(post("/contas").header("Authorization", tokenB)
                        .contentType(MediaType.APPLICATION_JSON).content(contaBJson.toString()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long contaB = objectMapper.readTree(respB).get("id").asLong();

        ObjectNode transf = objectMapper.createObjectNode();
        transf.put("contaOrigemId", contaA);
        transf.put("contaDestinoId", contaB);
        transf.put("valor", "100.00");

        mockMvc.perform(post("/transferencias")
                        .header("Authorization", tokenB)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transf.toString()))
                .andExpect(status().isNotFound());
    }
}
