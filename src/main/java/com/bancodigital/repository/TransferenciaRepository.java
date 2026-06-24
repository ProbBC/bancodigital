package com.bancodigital.repository;

import com.bancodigital.model.Transferencia;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {

    Optional<Transferencia> findByChaveIdempotencia(String chaveIdempotencia);
}
