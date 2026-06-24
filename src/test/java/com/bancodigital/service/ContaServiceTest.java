package com.bancodigital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.bancodigital.dto.ContaResponse;
import com.bancodigital.dto.CriarContaRequest;
import com.bancodigital.exception.ContaNaoEncontradaException;
import com.bancodigital.model.Conta;
import com.bancodigital.model.Usuario;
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

    private final Usuario dono = Usuario.builder()
            .id(1L).nome("Dono").email("dono@email.com").senha("hash").build();

    @Test
    void deveCriarContaComSaldoInicial() {
        CriarContaRequest request = new CriarContaRequest("Conta Corrente", new BigDecimal("1000.00"));
        when(contaRepository.save(any(Conta.class))).thenAnswer(invocacao -> {
            Conta c = invocacao.getArgument(0);
            c.setId(1L);
            return c;
        });

        ContaResponse response = contaService.criar(request, dono);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Conta Corrente");
        assertThat(response.saldo()).isEqualByComparingTo("1000.00");
    }

    @Test
    void deveRetornarContaDoUsuarioPorId() {
        Conta conta = Conta.builder()
                .id(7L)
                .usuario(dono)
                .nome("Conta Poupança")
                .saldo(new BigDecimal("250.00"))
                .dataCriacao(LocalDateTime.now())
                .build();
        when(contaRepository.findByIdAndUsuarioId(7L, 1L)).thenReturn(Optional.of(conta));

        ContaResponse response = contaService.buscarDoUsuario(7L, 1L);

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.saldo()).isEqualByComparingTo("250.00");
    }

    @Test
    void deveLancarExcecaoQuandoContaNaoPertenceAoUsuario() {
        when(contaRepository.findByIdAndUsuarioId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contaService.buscarDoUsuario(99L, 1L))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }
}
