package com.academia.demo.DTOS.Enderecos;

public record EnderecosDtos(
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado
) {
}
