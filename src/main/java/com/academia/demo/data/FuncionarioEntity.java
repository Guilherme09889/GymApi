package com.academia.demo.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class FuncionarioEntity extends PessoasEntity {

    @Column(nullable = false)
    private String cargo;

    public FuncionarioEntity(String cpf, String nome, boolean ativo, LocalDate data_Nascimento,
                             String telefone, String email, EnderecosEntity endereco,
                             LocalDateTime data_Atualizacao, String cargo)
    {
        super(cpf, nome, ativo, data_Nascimento, telefone, email, endereco, data_Atualizacao);
        setCargo(cargo);
    }

    public FuncionarioEntity() {
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.trim().isEmpty() || cargo.length() > 50) {
            throw new IllegalArgumentException("Cargo inválido");
        }
        this.cargo = cargo;
    }
}
