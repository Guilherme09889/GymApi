package com.academia.demo.DTOS.login;

// Corpo esperado em POST /auth/login. Login é feito por cpf (não email), ver
// comentário em CustomUserDetailService.
public record LoginRequest(
    String cpf,
    String senha
) {
}
