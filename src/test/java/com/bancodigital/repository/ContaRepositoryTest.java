package com.bancodigital.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bancodigital.model.Conta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
class ContaRepositoryTest {

    @Autowired
    private ContaRepository contaRepository;

    @Test
    void devePersistirERecuperarConta() {
        Conta conta = Conta.builder()
                .nome("Maria Silva")
                .saldo(new BigDecimal("1500.00"))
                .dataCriacao(LocalDateTime.now())
                .build();

        Conta salva = contaRepository.save(conta);

        assertThat(salva.getId()).isNotNull();
        assertThat(contaRepository.findById(salva.getId()))
                .get()
                .satisfies(c -> {
                    assertThat(c.getNome()).isEqualTo("Maria Silva");
                    assertThat(c.getSaldo()).isEqualByComparingTo("1500.00");
                });
    }

    @Test
    void buscarParaAtualizarDeveRetornarContaComLock() {
        Conta conta = Conta.builder()
                .nome("Joao Souza")
                .saldo(new BigDecimal("200.00"))
                .dataCriacao(LocalDateTime.now())
                .build();
        Long id = contaRepository.save(conta).getId();

        assertThat(contaRepository.buscarParaAtualizar(id))
                .get()
                .extracting(Conta::getSaldo)
                .satisfies(saldo -> assertThat((BigDecimal) saldo).isEqualByComparingTo("200.00"));
    }
}
