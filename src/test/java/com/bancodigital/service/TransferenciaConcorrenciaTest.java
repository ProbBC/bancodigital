package com.bancodigital.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.bancodigital.dto.TransferenciaRequest;
import com.bancodigital.model.Conta;
import com.bancodigital.model.Usuario;
import com.bancodigital.repository.ContaRepository;
import com.bancodigital.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Garante que transferências concorrentes não causam lost update:
 * o lock pessimista serializa os débitos sobre a mesma conta de origem.
 */
@SpringBootTest
@ActiveProfiles("test")
class TransferenciaConcorrenciaTest {

    @Autowired
    private TransferenciaService transferenciaService;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario novoUsuario() {
        return usuarioRepository.save(Usuario.builder()
                .nome("Titular concorrencia")
                .email("concorrencia-" + UUID.randomUUID() + "@email.com")
                .senha("hash")
                .dataCriacao(LocalDateTime.now())
                .build());
    }

    private Conta novaConta(Usuario dono, String saldo) {
        return contaRepository.save(Conta.builder()
                .usuario(dono)
                .nome("Conta concorrencia")
                .saldo(new BigDecimal(saldo))
                .dataCriacao(LocalDateTime.now())
                .build());
    }

    @Test
    void transferenciasConcorrentesMantemConsistencia() throws InterruptedException {
        int threads = 100;
        BigDecimal valor = new BigDecimal("10.00");
        Usuario dono = novoUsuario();
        Conta origem = novaConta(dono, "1000.00");   // 100 x 10 = 1000
        Conta destino = novaConta(dono, "0.00");

        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch largada = new CountDownLatch(1);
        CountDownLatch fim = new CountDownLatch(threads);
        AtomicInteger sucessos = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    largada.await();
                    transferenciaService.transferir(
                            new TransferenciaRequest(origem.getId(), destino.getId(), valor),
                            UUID.randomUUID().toString(),
                            dono.getId());
                    sucessos.incrementAndGet();
                } catch (Exception ignorada) {
                } finally {
                    fim.countDown();
                }
            });
        }

        largada.countDown();
        assertThat(fim.await(30, TimeUnit.SECONDS)).isTrue();
        pool.shutdownNow();

        BigDecimal saldoOrigem = contaRepository.findById(origem.getId()).orElseThrow().getSaldo();
        BigDecimal saldoDestino = contaRepository.findById(destino.getId()).orElseThrow().getSaldo();

        assertThat(sucessos.get()).isEqualTo(threads);
        assertThat(saldoOrigem).isEqualByComparingTo("0.00");
        assertThat(saldoDestino).isEqualByComparingTo("1000.00");

        assertThat(saldoOrigem.add(saldoDestino)).isEqualByComparingTo("1000.00");
    }
}
