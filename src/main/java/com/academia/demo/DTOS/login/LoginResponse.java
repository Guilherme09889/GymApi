package com.academia.demo.DTOS.login;

// Resposta de POST /auth/login: o JWT que o cliente deve mandar depois em
// "Authorization: Bearer <token>" nas rotas protegidas.
public record LoginResponse(
    String token
) {
}
