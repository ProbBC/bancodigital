package com.bancodigital.service;

import com.bancodigital.dto.TransferenciaRequest;
import com.bancodigital.dto.TransferenciaResponse;
import com.bancodigital.event.TransferenciaConcluida;
import com.bancodigital.exception.ContaNaoEncontradaException;
import com.bancodigital.exception.SaldoInsuficienteException;
import com.bancodigital.exception.TransferenciaInvalidaException;
import com.bancodigital.model.Conta;
import com.bancodigital.model.Transferencia;
import com.bancodigital.repository.ContaRepository;
import com.bancodigital.repository.TransferenciaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferenciaService {

    private final ContaRepository contaRepository;
    private final TransferenciaRepository transferenciaRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransferenciaService(ContaRepository contaRepository,
                                TransferenciaRepository transferenciaRepository,
                                ApplicationEventPublisher eventPublisher) {
        this.contaRepository = contaRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransferenciaResponse transferir(TransferenciaRequest request, String chaveIdempotencia,
                                            Long usuarioId) {
        Optional<Transferencia> jaProcessada =
                transferenciaRepository.findByChaveIdempotencia(chaveIdempotencia);
        if (jaProcessada.isPresent()) {
            return TransferenciaResponse.de(jaProcessada.get());
        }

        Long origemId = request.contaOrigemId();
        Long destinoId = request.contaDestinoId();
        BigDecimal valor = request.valor().setScale(2, RoundingMode.HALF_EVEN);

        if (origemId.equals(destinoId)) {
            throw new TransferenciaInvalidaException("Conta de origem e destino não podem ser a mesma");
        }

        // Aquisicao ordenada de locks (menor id primeiro) para evitar deadlock
        Long primeiroId = Math.min(origemId, destinoId);
        Long segundoId = Math.max(origemId, destinoId);
        Conta primeira = bloquear(primeiroId);
        Conta segunda = bloquear(segundoId);

        Conta origem = origemId.equals(primeira.getId()) ? primeira : segunda;
        Conta destino = origem == primeira ? segunda : primeira;

        if (!origem.getUsuario().getId().equals(usuarioId)) {
            throw new ContaNaoEncontradaException(origemId);
        }

        if (origem.getSaldo().compareTo(valor) < 0) {
            throw new SaldoInsuficienteException(origemId);
        }

        origem.setSaldo(origem.getSaldo().subtract(valor).setScale(2, RoundingMode.HALF_EVEN));
        destino.setSaldo(destino.getSaldo().add(valor).setScale(2, RoundingMode.HALF_EVEN));

        Transferencia transferencia = transferenciaRepository.save(Transferencia.builder()
                .contaOrigemId(origemId)
                .contaDestinoId(destinoId)
                .valor(valor)
                .dataHora(LocalDateTime.now())
                .chaveIdempotencia(chaveIdempotencia)
                .build());

        eventPublisher.publishEvent(new TransferenciaConcluida(
                transferencia.getId(),
                transferencia.getContaOrigemId(),
                transferencia.getContaDestinoId(),
                transferencia.getValor(),
                transferencia.getDataHora()));

        return TransferenciaResponse.de(transferencia);
    }

    private Conta bloquear(Long id) {
        return contaRepository.buscarParaAtualizar(id)
                .orElseThrow(() -> new ContaNaoEncontradaException(id));
    }
}
