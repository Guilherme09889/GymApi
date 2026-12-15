package com.academia.demo.DTOS.funcionários;

public record PatchFuncionarios(
        String cpf,
        String nome,
        Boolean ativo,
        String data_Nascimento,
        String telefone,
        String email,
        String senha,
        String cargo
){
    public boolean isEmpty() {
        return cpf == null && nome == null && ativo == null
                && data_Nascimento == null && telefone == null
                && email == null && senha == null && cargo == null;
    }
}
