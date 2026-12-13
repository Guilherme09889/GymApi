package com.academia.demo.utils;

import java.util.Optional;

public class PessoasUtils {

    public static void validarCpfUnico(Optional<?> pessoaExistente) {
        if (pessoaExistente.isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }
    }
}