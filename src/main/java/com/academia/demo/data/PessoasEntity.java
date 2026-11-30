package com.academia.demo.data;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;

@MappedSuperclass
public class PessoasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String cpf;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column
    private boolean ativo;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate data_Nascimento;

    @Column
    private String telefone;

    @Column
    private String email;

    @OneToOne
    @JoinColumn(name = "endereco_id", referencedColumnName = "id")
    private EnderecosEntity endereco;

    @Column(nullable = false)
    private LocalDateTime data_Cadastro;

    @Column
    private LocalDateTime data_Atualizacao;


    public PessoasEntity(String cpf, String nome, boolean ativo, LocalDate data_Nascimento,
                         String telefone, String email, EnderecosEntity endereco,
                         LocalDateTime data_Atualizacao) {
        setCpf(cpf);
        setNome(nome);
        this.ativo = ativo;
        this.data_Nascimento = data_Nascimento;
        setTelefone(telefone);
        setEmail(email);
        this.endereco = endereco;
        this.data_Atualizacao = data_Atualizacao;
    }

    public PessoasEntity() {
    }

    public void setCpf(String cpf){
        if(cpf == null || cpf.length() != 11){
            throw new IllegalArgumentException("CPF inválido");
        }
        this.cpf = cpf;
    }

    public void setNome(String nome) {
        if (nome == null || nome.length() > 100 || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome inválido");
        }
        this.nome = nome;
    }

    public void setTelefone(String telefone) {
        if (telefone != null && telefone.length() > 15) {
            throw new IllegalArgumentException("Telefone inválido");
        }
        this.telefone = telefone;
    }

    public void setEmail(String email) {
        if (email != null && email.length() > 100) {
            throw new IllegalArgumentException("Email inválido");
        }
        this.email = email;
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDate getData_Nascimento() {
        return data_Nascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public EnderecosEntity getEndereco() {
        return endereco;
    }

    public LocalDateTime getData_Cadastro() {
        return data_Cadastro;
    }

    public LocalDateTime getData_Atualizacao() {
        return data_Atualizacao;
    }
}
