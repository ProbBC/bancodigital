package com.bancodigital.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bancodigital.model.Conta;
import com.bancodigital.model.Usuario;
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

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Usuario novoUsuario(String email) {
        return usuarioRepository.save(Usuario.builder()
                .nome("Titular")
                .email(email)
                .senha("hash")
                .dataCriacao(LocalDateTime.now())
                .build());
    }

    @Test
    void devePersistirERecuperarConta() {
        Usuario dono = novoUsuario("persistir@email.com");
        Conta conta = Conta.builder()
                .usuario(dono)
                .nome("Conta Corrente")
                .saldo(new BigDecimal("1500.00"))
                .dataCriacao(LocalDateTime.now())
                .build();

        Conta salva = contaRepository.save(conta);

        assertThat(salva.getId()).isNotNull();
        assertThat(contaRepository.findById(salva.getId()))
                .get()
                .satisfies(c -> {
                    assertThat(c.getNome()).isEqualTo("Conta Corrente");
                    assertThat(c.getSaldo()).isEqualByComparingTo("1500.00");
                });
    }

    @Test
    void buscarParaAtualizarDeveRetornarContaComLock() {
        Usuario dono = novoUsuario("lock@email.com");
        Conta conta = Conta.builder()
                .usuario(dono)
                .nome("Conta Poupança")
                .saldo(new BigDecimal("200.00"))
                .dataCriacao(LocalDateTime.now())
                .build();
        Long id = contaRepository.save(conta).getId();

        assertThat(contaRepository.buscarParaAtualizar(id))
                .get()
                .extracting(Conta::getSaldo)
                .satisfies(saldo -> assertThat((BigDecimal) saldo).isEqualByComparingTo("200.00"));
    }

    @Test
    void findByUsuarioIdDeveRetornarApenasContasDoDono() {
        Usuario dono = novoUsuario("dono-filtro@email.com");
        Usuario outro = novoUsuario("outro-filtro@email.com");
        contaRepository.save(Conta.builder().usuario(dono).nome("C1")
                .saldo(new BigDecimal("10.00")).dataCriacao(LocalDateTime.now()).build());
        contaRepository.save(Conta.builder().usuario(dono).nome("C2")
                .saldo(new BigDecimal("20.00")).dataCriacao(LocalDateTime.now()).build());
        contaRepository.save(Conta.builder().usuario(outro).nome("C3")
                .saldo(new BigDecimal("30.00")).dataCriacao(LocalDateTime.now()).build());

        assertThat(contaRepository.findByUsuarioId(dono.getId())).hasSize(2);
        assertThat(contaRepository.findByUsuarioId(outro.getId())).hasSize(1);
    }
}
