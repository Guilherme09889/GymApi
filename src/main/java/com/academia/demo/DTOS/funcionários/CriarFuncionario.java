package com.academia.demo.DTOS.funcionários;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;

public record CriarFuncionario(
        String cpf,
        String nome,
        boolean ativo,
        String data_Nascimento,
        String telefone,
        String email,
        EnderecosDtos endereco,
        String senha,
        String cargo
) {
}
