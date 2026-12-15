package com.academia.demo.data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FuncionarioEntityTest {

    private FuncionarioEntity novoFuncionario() {
        return new FuncionarioEntity();
    }

    private EnderecosEntity enderecoValido() {
        return new EnderecosEntity(
                "12345-678", "Rua das Flores", "123", "Apto 1", "Centro", "Curitiba", "pr");
    }

    //cargo

    @Test
    @DisplayName("Deve aceitar cargo válido")
    void deveAceitarCargoValido() {
        FuncionarioEntity funcionario = novoFuncionario();
        funcionario.setCargo("Analista");
        assertEquals("Analista", funcionario.getCargo());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deve rejeitar cargo nulo, vazio ou só com espaços")
    void deveRejeitarCargoVazio(String cargoInvalido) {
        FuncionarioEntity funcionario = novoFuncionario();
        assertThrows(IllegalArgumentException.class, () -> funcionario.setCargo(cargoInvalido));
    }

    @Test
    @DisplayName("Deve aceitar cargo no limite de 50 caracteres")
    void deveAceitarCargoNoLimite() {
        FuncionarioEntity funcionario = novoFuncionario();
        String cargo = "A".repeat(50);
        funcionario.setCargo(cargo);
        assertEquals(50, funcionario.getCargo().length());
    }

    @Test
    @DisplayName("Deve rejeitar cargo acima de 50 caracteres")
    void deveRejeitarCargoMuitoLongo() {
        FuncionarioEntity funcionario = novoFuncionario();
        String cargo = "A".repeat(51);
        assertThrows(IllegalArgumentException.class, () -> funcionario.setCargo(cargo));
    }

    //construtor

    @Test
    @DisplayName("Construtor deve preencher todos os campos quando os dados são válidos")
    void construtorDevePreencherCamposValidos() {
        EnderecosEntity endereco = enderecoValido();
        LocalDate dataNascimento = LocalDate.of(1990, 5, 20);

        FuncionarioEntity funcionario = new FuncionarioEntity(
                "12345678901", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, endereco, null, "Analista", 1);

        assertEquals("12345678901", funcionario.getCpf());
        assertEquals("Maria da Silva", funcionario.getNome());
        assertTrue(funcionario.isAtivo());
        assertEquals(dataNascimento, funcionario.getData_Nascimento());
        assertEquals("11999999999", funcionario.getTelefone());
        assertEquals("maria.silva@exemplo.com", funcionario.getEmail());
        assertEquals("senha123", funcionario.getSenha());
        assertEquals(Role.ADMIN, funcionario.getRole());
        assertEquals(endereco, funcionario.getEndereco());
        assertNotNull(funcionario.getData_Cadastro());
        assertNull(funcionario.getData_Atualizacao());
        assertEquals("Analista", funcionario.getCargo());
        assertEquals("F" + java.time.Year.now() + "-0001", funcionario.getMatricula());
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando o cargo é inválido")
    void construtorDevePropagarExcecaoComCargoInvalido() {
        EnderecosEntity endereco = enderecoValido();
        LocalDate dataNascimento = LocalDate.of(1990, 5, 20);

        assertThrows(IllegalArgumentException.class, () -> new FuncionarioEntity(
                "12345678901", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, endereco, null, "", 1));
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando um campo herdado é inválido")
    void construtorDevePropagarExcecaoComDadoHerdadoInvalido() {
        EnderecosEntity endereco = enderecoValido();
        LocalDate dataNascimento = LocalDate.of(1990, 5, 20);

        assertThrows(IllegalArgumentException.class, () -> new FuncionarioEntity(
                "cpf-invalido", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, endereco, null, "Analista", 1));
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando o endereço é nulo")
    void construtorDevePropagarExcecaoComEnderecoNulo() {
        LocalDate dataNascimento = LocalDate.of(1990, 5, 20);

        assertThrows(IllegalArgumentException.class, () -> new FuncionarioEntity(
                "12345678901", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, null, null, "Analista", 1));
    }
}
