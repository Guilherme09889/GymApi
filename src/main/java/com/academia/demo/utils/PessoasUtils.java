package com.academia.demo.utils;

import java.util.Optional;

public class PessoasUtils {

    public static void validarCpfUnico(Optional<?> pessoaExistente) {
        if (pessoaExistente.isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }
    }

    public static void validarTelefoneUnico(Optional<?> x){
        if(x.isPresent()){
            throw new IllegalArgumentException("Telefone já cadastrado");
        }
    }

    public static void validarEmailUnico(Optional<?> x){
        if(x.isPresent()){
            throw new IllegalArgumentException("Email já cadastrado");
        }
    }
}