package com.academia.demo.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;

@Entity
public class FuncionarioEntity extends PessoasEntity{

    @Column(nullable = false, unique = true)
    private String matricula;

    @Column(nullable = false)
    private String cargo;

    public FuncionarioEntity(String cpf, String nome, boolean ativo, LocalDate data_Nascimento,
                             String telefone, String email,String senha, Role role, EnderecosEntity endereco,
                             LocalDateTime data_Atualizacao, String cargo, Integer numeroSequencial)
    {
        super(cpf, nome, ativo, data_Nascimento, telefone, email, senha, role, endereco, data_Atualizacao);
        setCargo(cargo);
        setMatricula(numeroSequencial);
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

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(Integer numeroSequencial) {
        if (numeroSequencial == null || numeroSequencial <= 0) {
            throw new IllegalArgumentException("Número sequencial de matrícula inválido");
        }
        this.matricula = "F" + Year.now() + "-" + String.format("%04d", numeroSequencial);
    }
}
