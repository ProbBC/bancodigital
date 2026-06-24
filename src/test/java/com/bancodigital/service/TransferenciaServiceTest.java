package com.bancodigital.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bancodigital.dto.TransferenciaRequest;
import com.bancodigital.dto.TransferenciaResponse;
import com.bancodigital.event.TransferenciaConcluida;
import com.bancodigital.exception.ContaNaoEncontradaException;
import com.bancodigital.exception.SaldoInsuficienteException;
import com.bancodigital.exception.TransferenciaInvalidaException;
import com.bancodigital.model.Conta;
import com.bancodigital.model.Transferencia;
import com.bancodigital.model.Usuario;
import com.bancodigital.repository.ContaRepository;
import com.bancodigital.repository.TransferenciaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    private static final String CHAVE = "chave-idem-1";
    private static final Long USUARIO_ID = 1L;

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private TransferenciaRepository transferenciaRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TransferenciaService transferenciaService;

    private Usuario usuario(Long id) {
        return Usuario.builder().id(id).nome("Usuario " + id).email(id + "@email.com").senha("hash").build();
    }

    private Conta conta(Long id, String saldo, Long donoId) {
        return Conta.builder().id(id).usuario(usuario(donoId)).nome("Conta " + id)
                .saldo(new BigDecimal(saldo)).build();
    }

    private TransferenciaRequest req(Long origem, Long destino, String valor) {
        return new TransferenciaRequest(origem, destino, new BigDecimal(valor));
    }

    @Test
    void deveTransferirComSucessoEAtualizarSaldos() {
        Conta origem = conta(1L, "1000.00", USUARIO_ID);
        Conta destino = conta(2L, "500.00", 2L);
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.empty());
        when(contaRepository.buscarParaAtualizar(1L)).thenReturn(Optional.of(origem));
        when(contaRepository.buscarParaAtualizar(2L)).thenReturn(Optional.of(destino));
        when(transferenciaRepository.save(any(Transferencia.class)))
                .thenAnswer(inv -> { Transferencia t = inv.getArgument(0); t.setId(10L); return t; });

        TransferenciaResponse resposta = transferenciaService.transferir(req(1L, 2L, "300.00"), CHAVE, USUARIO_ID);

        assertThat(origem.getSaldo()).isEqualByComparingTo("700.00");
        assertThat(destino.getSaldo()).isEqualByComparingTo("800.00");
        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.valor()).isEqualByComparingTo("300.00");
        assertThat(resposta.chaveIdempotencia()).isEqualTo(CHAVE);
        // Evento de notificação publicado (será entregue ao RabbitMQ após o commit)
        verify(eventPublisher).publishEvent(any(TransferenciaConcluida.class));
    }

    @Test
    void deveRetornarResultadoOriginalQuandoChaveJaProcessada() {
        Transferencia original = Transferencia.builder()
                .id(99L).contaOrigemId(1L).contaDestinoId(2L)
                .valor(new BigDecimal("300.00")).dataHora(LocalDateTime.now())
                .chaveIdempotencia(CHAVE).build();
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.of(original));

        TransferenciaResponse resposta = transferenciaService.transferir(req(1L, 2L, "300.00"), CHAVE, USUARIO_ID);

        assertThat(resposta.id()).isEqualTo(99L);
        verify(contaRepository, never()).buscarParaAtualizar(any());
        verify(transferenciaRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void deveLancarContaNaoEncontradaQuandoOrigemNaoPertenceAoUsuario() {
        Conta origem = conta(1L, "1000.00", 999L);
        Conta destino = conta(2L, "0.00", USUARIO_ID);
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.empty());
        when(contaRepository.buscarParaAtualizar(1L)).thenReturn(Optional.of(origem));
        when(contaRepository.buscarParaAtualizar(2L)).thenReturn(Optional.of(destino));

        assertThatThrownBy(() -> transferenciaService.transferir(req(1L, 2L, "100.00"), CHAVE, USUARIO_ID))
                .isInstanceOf(ContaNaoEncontradaException.class);
        verify(transferenciaRepository, never()).save(any());
    }

    @Test
    void deveLancarQuandoSaldoInsuficiente() {
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.empty());
        when(contaRepository.buscarParaAtualizar(1L)).thenReturn(Optional.of(conta(1L, "100.00", USUARIO_ID)));
        when(contaRepository.buscarParaAtualizar(2L)).thenReturn(Optional.of(conta(2L, "0.00", 2L)));

        assertThatThrownBy(() -> transferenciaService.transferir(req(1L, 2L, "300.00"), CHAVE, USUARIO_ID))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    void deveLancarQuandoContaOrigemIgualDestino() {
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transferenciaService.transferir(req(1L, 1L, "50.00"), CHAVE, USUARIO_ID))
                .isInstanceOf(TransferenciaInvalidaException.class);
    }

    @Test
    void deveLancarQuandoContaNaoEncontrada() {
        when(transferenciaRepository.findByChaveIdempotencia(CHAVE)).thenReturn(Optional.empty());
        when(contaRepository.buscarParaAtualizar(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transferenciaService.transferir(req(1L, 2L, "50.00"), CHAVE, USUARIO_ID))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }
}
