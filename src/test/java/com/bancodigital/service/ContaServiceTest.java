package com.bancodigital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.bancodigital.dto.ContaResponse;
import com.bancodigital.dto.CriarContaRequest;
import com.bancodigital.exception.ContaNaoEncontradaException;
import com.bancodigital.model.Conta;
import com.bancodigital.repository.ContaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContaServiceTest {

    @Mock
    private ContaRepository contaRepository;

    @InjectMocks
    private ContaService contaService;

    @Test
    void deveCriarContaComSaldoInicial() {
        CriarContaRequest request = new CriarContaRequest("Maria Silva", new BigDecimal("1000.00"));
        when(contaRepository.save(any(Conta.class))).thenAnswer(invocacao -> {
            Conta c = invocacao.getArgument(0);
            c.setId(1L);
            return c;
        });

        ContaResponse response = contaService.criar(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Maria Silva");
        assertThat(response.saldo()).isEqualByComparingTo("1000.00");
    }

    @Test
    void deveRetornarContaPorId() {
        Conta conta = Conta.builder()
                .id(7L)
                .nome("João Souza")
                .saldo(new BigDecimal("250.00"))
                .dataCriacao(LocalDateTime.now())
                .build();
        when(contaRepository.findById(7L)).thenReturn(Optional.of(conta));

        ContaResponse response = contaService.buscarPorId(7L);

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.saldo()).isEqualByComparingTo("250.00");
    }

    @Test
    void deveLancarExcecaoQuandoContaNaoExiste() {
        when(contaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contaService.buscarPorId(99L))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }
}
