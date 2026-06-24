package com.bancodigital.repository;

import com.bancodigital.model.Conta;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    /**
     * Busca a conta aplicando lock pessimista.
     * Deve ser chamado dentro de uma transacao; mantem a linha bloqueada ate o commit,
     * impedindo que transferencias concorrentes leiam/atualizem o mesmo saldo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Conta c WHERE c.id = :id")
    Optional<Conta> buscarParaAtualizar(@Param("id") Long id);

    List<Conta> findByUsuarioId(Long usuarioId);

    Optional<Conta> findByIdAndUsuarioId(Long id, Long usuarioId);
}
