package com.academia.demo.data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EnderecosEntityTest {

    private EnderecosEntity novoEndereco() {
        return new EnderecosEntity();
    }


    @Test
    @DisplayName("Deve aceitar CEP sem hífen")
    void aceitarCepSemHifen() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setCep("12345678");
        assertEquals("12345678", endereco.getCep());
    }

    @Test
    @DisplayName("Deve aceitar CEP com hífen")
    void aceitarCepComHifen() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setCep("12345-678");
        assertEquals("12345-678", endereco.getCep());
    }

    @Test
    @DisplayName("Deve rejeitar CEP curto")
    void deveRejeitarCepCurto() {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setCep("123"));
    }

    @Test
    @DisplayName("Deve rejeitar CEP com letras")
    void deveRejeitarCepComLetras() {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setCep("abcde-123"));
    }

    @Test
    @DisplayName("Deve rejeitar CEP nulo")
    void deveRejeitarCepNulo() {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setCep(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234-567", "123456-78", "12345--678", " 12345-678", "12345-678 "})
    @DisplayName("Deve rejeitar CEP com formato inválido")
    void deveRejeitarCepFormatoInvalido(String cepInvalido) {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setCep(cepInvalido));
    }


    @Test
    @DisplayName("Deve aceitar logradouro válido")
    void deveAceitarLogradouroValido() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setLogradouro("Rua das Flores");
        assertEquals("Rua das Flores", endereco.getLogradouro());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deve rejeitar logradouro nulo, vazio ou só com espaços")
    void deveRejeitarLogradouroVazio(String logradouroInvalido) {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setLogradouro(logradouroInvalido));
    }

    @Test
    @DisplayName("Deve aceitar logradouro no limite de 150 caracteres")
    void deveAceitarLogradouroNoLimite() {
        EnderecosEntity endereco = novoEndereco();
        String logradouro = "A".repeat(150);
        endereco.setLogradouro(logradouro);
        assertEquals(150, endereco.getLogradouro().length());
    }

    @Test
    @DisplayName("Deve rejeitar logradouro acima de 150 caracteres")
    void deveRejeitarLogradouroMuitoLongo() {
        EnderecosEntity endereco = novoEndereco();
        String logradouro = "A".repeat(151);
        assertThrows(IllegalArgumentException.class, () -> endereco.setLogradouro(logradouro));
    }



    @Test
    @DisplayName("Deve aceitar número válido")
    void deveAceitarNumeroValido() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setNumero("123");
        assertEquals("123", endereco.getNumero());
    }

    @Test
    @DisplayName("Deve aceitar número não numérico, como S/N")
    void deveAceitarNumeroSemNumeracao() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setNumero("S/N");
        assertEquals("S/N", endereco.getNumero());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deve rejeitar número nulo, vazio ou só com espaços")
    void deveRejeitarNumeroVazio(String numeroInvalido) {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setNumero(numeroInvalido));
    }

    @Test
    @DisplayName("Deve aceitar número no limite de 10 caracteres")
    void deveAceitarNumeroNoLimite() {
        EnderecosEntity endereco = novoEndereco();
        String numero = "1".repeat(10);
        endereco.setNumero(numero);
        assertEquals(10, endereco.getNumero().length());
    }

    @Test
    @DisplayName("Deve rejeitar número acima de 10 caracteres")
    void deveRejeitarNumeroMuitoLongo() {
        EnderecosEntity endereco = novoEndereco();
        String numero = "1".repeat(11);
        assertThrows(IllegalArgumentException.class, () -> endereco.setNumero(numero));
    }


    @Test
    @DisplayName("Deve aceitar complemento nulo, por ser opcional")
    void deveAceitarComplementoNulo() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setComplemento(null);
        assertNull(endereco.getComplemento());
    }

    @Test
    @DisplayName("Deve aceitar complemento no limite de 100 caracteres")
    void deveAceitarComplementoNoLimite() {
        EnderecosEntity endereco = novoEndereco();
        String complemento = "A".repeat(100);
        endereco.setComplemento(complemento);
        assertEquals(100, endereco.getComplemento().length());
    }

    @Test
    @DisplayName("Deve rejeitar complemento acima de 100 caracteres")
    void deveRejeitarComplementoMuitoLongo() {
        EnderecosEntity endereco = novoEndereco();
        String complemento = "A".repeat(101);
        assertThrows(IllegalArgumentException.class, () -> endereco.setComplemento(complemento));
    }


    @Test
    @DisplayName("Deve aceitar bairro nulo, por ser opcional")
    void deveAceitarBairroNulo() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setBairro(null);
        assertNull(endereco.getBairro());
    }

    @Test
    @DisplayName("Deve aceitar bairro no limite de 100 caracteres")
    void deveAceitarBairroNoLimite() {
        EnderecosEntity endereco = novoEndereco();
        String bairro = "A".repeat(100);
        endereco.setBairro(bairro);
        assertEquals(100, endereco.getBairro().length());
    }

    @Test
    @DisplayName("Deve rejeitar bairro acima de 100 caracteres")
    void deveRejeitarBairroMuitoLongo() {
        EnderecosEntity endereco = novoEndereco();
        String bairro = "A".repeat(101);
        assertThrows(IllegalArgumentException.class, () -> endereco.setBairro(bairro));
    }


    @Test
    @DisplayName("Deve aceitar cidade válida")
    void deveAceitarCidadeValida() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setCidade("Curitiba");
        assertEquals("Curitiba", endereco.getCidade());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deve rejeitar cidade nula, vazia ou só com espaços")
    void deveRejeitarCidadeVazia(String cidadeInvalida) {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setCidade(cidadeInvalida));
    }

    @Test
    @DisplayName("Deve rejeitar cidade acima de 100 caracteres")
    void deveRejeitarCidadeMuitoLonga() {
        EnderecosEntity endereco = novoEndereco();
        String cidade = "A".repeat(101);
        assertThrows(IllegalArgumentException.class, () -> endereco.setCidade(cidade));
    }


    @Test
    @DisplayName("Deve aceitar estado válido e converter para maiúsculas")
    void deveConverterEstadoParaMaiusculas() {
        EnderecosEntity endereco = novoEndereco();
        endereco.setEstado("pr");
        assertEquals("PR", endereco.getEstado());
    }

    @Test
    @DisplayName("Deve rejeitar estado nulo")
    void deveRejeitarEstadoNulo() {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setEstado(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"P", "PRR", "1R", "P1", ""})
    @DisplayName("Deve rejeitar estado com formato inválido")
    void deveRejeitarEstadoFormatoInvalido(String estadoInvalido) {
        EnderecosEntity endereco = novoEndereco();
        assertThrows(IllegalArgumentException.class, () -> endereco.setEstado(estadoInvalido));
    }


    @Test
    @DisplayName("Construtor deve preencher todos os campos quando os dados são válidos")
    void construtorDevePreencherCamposValidos() {
        EnderecosEntity endereco = new EnderecosEntity(
                "12345-678", "Rua das Flores", "123", "Apto 1", "Centro", "Curitiba", "pr");

        assertEquals("12345-678", endereco.getCep());
        assertEquals("Rua das Flores", endereco.getLogradouro());
        assertEquals("123", endereco.getNumero());
        assertEquals("Apto 1", endereco.getComplemento());
        assertEquals("Centro", endereco.getBairro());
        assertEquals("Curitiba", endereco.getCidade());
        assertEquals("PR", endereco.getEstado());
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando um campo obrigatório é inválido")
    void construtorDevePropagarExcecaoComDadoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new EnderecosEntity(
                "cep-invalido", "Rua das Flores", "123", null, null, "Curitiba", "PR"));
    }
}
