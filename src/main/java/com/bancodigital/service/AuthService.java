package com.bancodigital.service;

import com.bancodigital.dto.LoginRequest;
import com.bancodigital.dto.RegistrarUsuarioRequest;
import com.bancodigital.dto.TokenResponse;
import com.bancodigital.dto.UsuarioResponse;
import com.bancodigital.exception.EmailJaCadastradoException;
import com.bancodigital.model.Usuario;
import com.bancodigital.repository.UsuarioRepository;
import com.bancodigital.security.JwtService;
import java.time.LocalDateTime;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponse registrar(RegistrarUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .dataCriacao(LocalDateTime.now())
                .build();

        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    public TokenResponse autenticar(LoginRequest request) {
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha()));

        UserDetails usuario = (UserDetails) autenticacao.getPrincipal();
        String token = jwtService.gerarToken(usuario);
        return TokenResponse.bearer(token, jwtService.getExpiracaoSegundos());
    }
}
