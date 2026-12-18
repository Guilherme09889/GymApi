package com.academia.demo.controller;

import com.academia.demo.DTOS.login.LoginRequest;
import com.academia.demo.DTOS.login.LoginResponse;
import com.academia.demo.data.PessoasEntity;
import com.academia.demo.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Único ponto de entrada pra trocar cpf+senha por um JWT. É a rota que fica
// permitAll() em SecurityConfig, porque ninguém tem token antes de logar.
@RestController
@RequestMapping("/auth")
public class AuthController {

    // Orquestra a validação: por baixo dos panos usa CustomUserDetailService
    // (busca o funcionário por cpf) + o PasswordEncoder (BCrypt) pra comparar a senha.
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest dto) {
        try {
            // authenticate() dispara o fluxo: UserDetailsService carrega a entidade pelo
            // cpf -> PasswordEncoder compara a senha enviada com o hash salvo no banco.
            // Se não bater, lança BadCredentialsException (capturado abaixo).
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.cpf(), dto.senha())
            );

            // Em caso de sucesso, o principal devolvido é a própria entidade
            // (FuncionarioEntity extends PessoasEntity implements UserDetails) que
            // o CustomUserDetailService retornou do banco.
            PessoasEntity pessoa = (PessoasEntity) authentication.getPrincipal();
            String token = tokenService.gerarToken(pessoa);

            return ResponseEntity.ok(new LoginResponse(token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("CPF ou senha inválidos");
        }
    }
}