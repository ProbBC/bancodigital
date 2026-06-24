package com.bancodigital.service;

import com.bancodigital.dto.ContaResponse;
import com.bancodigital.dto.CriarContaRequest;
import com.bancodigital.exception.ContaNaoEncontradaException;
import com.bancodigital.model.Conta;
import com.bancodigital.repository.ContaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContaService {

    private final ContaRepository contaRepository;

    public ContaService(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Transactional
    public ContaResponse criar(CriarContaRequest request) {
        Conta conta = Conta.builder()
                .nome(request.nome())
                .saldo(request.saldoInicial())
                .dataCriacao(LocalDateTime.now())
                .build();

        return ContaResponse.de(contaRepository.save(conta));
    }

    @Transactional(readOnly = true)
    public ContaResponse buscarPorId(Long id) {
        Conta conta = contaRepository.findById(id)
                .orElseThrow(() -> new ContaNaoEncontradaException(id));
        return ContaResponse.de(conta);
    }

    @Transactional(readOnly = true)
    public List<ContaResponse> listar() {
        return contaRepository.findAll().stream()
                .map(ContaResponse::de)
                .toList();
    }
}
