package com.academia.demo.data;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@MappedSuperclass
public class PessoasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column
    private boolean ativo;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate data_Nascimento;

    @Column(unique = true)
    private String telefone;

    @Column
    private String email;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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
        setAtivo(ativo);
        setData_Nascimento(data_Nascimento);
        setTelefone(telefone);
        setEmail(email);
        setEndereco(endereco);
        setData_Cadastro(LocalDateTime.now());
        setData_Atualizacao(data_Atualizacao);
    }

    public PessoasEntity() {
    }

    public void setCpf(String cpf){
        if(cpf == null || !cpf.matches("\\d{11}")){
            throw new IllegalArgumentException("CPF inválido");
        }
        this.cpf = cpf;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty() || nome.length() > 100) {
            throw new IllegalArgumentException("Nome inválido");
        }
        this.nome = nome;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setData_Nascimento(LocalDate data_Nascimento) {
        if (data_Nascimento == null || data_Nascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento inválida");
        }
        this.data_Nascimento = data_Nascimento;
    }

    public void setTelefone(String telefone) {
        if (telefone != null && !telefone.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("Telefone inválido");
        }
        this.telefone = telefone;
    }

    public void setEmail(String email) {
        if (email != null && (email.length() > 100 || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$"))) {
            throw new IllegalArgumentException("Email inválido");
        }
        this.email = email;
    }

    public void setEndereco(EnderecosEntity endereco) {
        if (endereco == null) {
            throw new IllegalArgumentException("Endereço inválido");
        }
        this.endereco = endereco;
    }

    public void setData_Cadastro(LocalDateTime data_Cadastro) {
        if (data_Cadastro == null || data_Cadastro.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Data de cadastro inválida");
        }
        this.data_Cadastro = data_Cadastro;
    }

    public void setData_Atualizacao(LocalDateTime data_Atualizacao) {
        if (data_Atualizacao != null && data_Atualizacao.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Data de atualização inválida");
        }
        this.data_Atualizacao = data_Atualizacao;
    }

    public Integer getId() {
        return id;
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
