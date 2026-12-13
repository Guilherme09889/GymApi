package com.academia.demo.DTOS.funcionários;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FuncionarioDto(
        Integer id,
        String cpf,
        String nome,
        boolean ativo,
        LocalDate data_Nascimento,
        String telefone,
        String email,
        EnderecosDtos endereco,
        String cargo,
        LocalDateTime data_Cadastro,
        LocalDateTime data_Atualizacao
) {
}