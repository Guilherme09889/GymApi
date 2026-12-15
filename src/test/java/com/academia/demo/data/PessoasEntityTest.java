package com.academia.demo.data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PessoasEntityTest {

    private PessoasEntity novaPessoa() {
        return new PessoasEntity();
    }

    private EnderecosEntity enderecoValido() {
        return new EnderecosEntity(
                "12345-678", "Rua das Flores", "123", "Apto 1", "Centro", "Curitiba", "pr");
    }

    //cpf

    @Test
    @DisplayName("Deve aceitar CPF válido com 11 dígitos")
    void deveAceitarCpfValido() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setCpf("12345678901");
        assertEquals("12345678901", pessoa.getCpf());
    }

    @Test
    @DisplayName("Deve rejeitar CPF nulo")
    void deveRejeitarCpfNulo() {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setCpf(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "123456789012", "1234567890", "123.456.789-01", "abcdefghijk"})
    @DisplayName("Deve rejeitar CPF com tamanho ou formato inválido")
    void deveRejeitarCpfFormatoInvalido(String cpfInvalido) {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setCpf(cpfInvalido));
    }

    //nome

    @Test
    @DisplayName("Deve aceitar nome válido")
    void deveAceitarNomeValido() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setNome("Maria da Silva");
        assertEquals("Maria da Silva", pessoa.getNome());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deve rejeitar nome nulo, vazio ou só com espaços")
    void deveRejeitarNomeVazio(String nomeInvalido) {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setNome(nomeInvalido));
    }

    @Test
    @DisplayName("Deve aceitar nome no limite de 100 caracteres")
    void deveAceitarNomeNoLimite() {
        PessoasEntity pessoa = novaPessoa();
        String nome = "A".repeat(100);
        pessoa.setNome(nome);
        assertEquals(100, pessoa.getNome().length());
    }

    @Test
    @DisplayName("Deve rejeitar nome acima de 100 caracteres")
    void deveRejeitarNomeMuitoLongo() {
        PessoasEntity pessoa = novaPessoa();
        String nome = "A".repeat(101);
        assertThrows(IllegalArgumentException.class, () -> pessoa.setNome(nome));
    }

    //ativo

    @Test
    @DisplayName("Deve aceitar ativo true e false")
    void deveAceitarAtivoTrueEFalse() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setAtivo(true);
        assertTrue(pessoa.isAtivo());

        pessoa.setAtivo(false);
        assertFalse(pessoa.isAtivo());
    }

    //data nascimento

    @Test
    @DisplayName("Deve aceitar data de nascimento no passado")
    void deveAceitarDataNascimentoPassada() {
        PessoasEntity pessoa = novaPessoa();
        LocalDate dataNascimento = LocalDate.of(1990, 5, 20);
        pessoa.setData_Nascimento(dataNascimento);
        assertEquals(dataNascimento, pessoa.getData_Nascimento());
    }

    @Test
    @DisplayName("Deve aceitar data de nascimento igual a hoje")
    void deveAceitarDataNascimentoHoje() {
        PessoasEntity pessoa = novaPessoa();
        LocalDate hoje = LocalDate.now();
        pessoa.setData_Nascimento(hoje);
        assertEquals(hoje, pessoa.getData_Nascimento());
    }

    @Test
    @DisplayName("Deve rejeitar data de nascimento nula")
    void deveRejeitarDataNascimentoNula() {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setData_Nascimento(null));
    }

    @Test
    @DisplayName("Deve rejeitar data de nascimento futura")
    void deveRejeitarDataNascimentoFutura() {
        PessoasEntity pessoa = novaPessoa();
        LocalDate dataFutura = LocalDate.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> pessoa.setData_Nascimento(dataFutura));
    }

    //telefone

    @Test
    @DisplayName("Deve aceitar telefone nulo, por ser opcional")
    void deveAceitarTelefoneNulo() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setTelefone(null);
        assertNull(pessoa.getTelefone());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1199999999", "119999999999999"})
    @DisplayName("Deve aceitar telefone nos limites de 10 e 15 dígitos")
    void deveAceitarTelefoneNosLimites(String telefoneValido) {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setTelefone(telefoneValido);
        assertEquals(telefoneValido, pessoa.getTelefone());
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "1234567890123456", "(11)99999-9999", "11999999999abc"})
    @DisplayName("Deve rejeitar telefone com tamanho ou formato inválido")
    void deveRejeitarTelefoneFormatoInvalido(String telefoneInvalido) {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setTelefone(telefoneInvalido));
    }

    //email

    @Test
    @DisplayName("Deve aceitar email nulo, por ser opcional")
    void deveAceitarEmailNulo() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setEmail(null);
        assertNull(pessoa.getEmail());
    }

    @Test
    @DisplayName("Deve aceitar email válido")
    void deveAceitarEmailValido() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setEmail("maria.silva@exemplo.com");
        assertEquals("maria.silva@exemplo.com", pessoa.getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {"email-sem-arroba.com", "@exemplo.com", "maria@", "maria@exemplo", "maria silva@exemplo.com"})
    @DisplayName("Deve rejeitar email com formato inválido")
    void deveRejeitarEmailFormatoInvalido(String emailInvalido) {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setEmail(emailInvalido));
    }

    @Test
    @DisplayName("Deve rejeitar email acima de 100 caracteres")
    void deveRejeitarEmailMuitoLongo() {
        PessoasEntity pessoa = novaPessoa();
        String emailLongo = "a".repeat(95) + "@a.com";
        assertThrows(IllegalArgumentException.class, () -> pessoa.setEmail(emailLongo));
    }

    //senha

    @Test
    @DisplayName("Deve aceitar senha válida")
    void deveAceitarSenhaValida() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setSenha("senha123");
        assertEquals("senha123", pessoa.getSenha());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   ", "123"})
    @DisplayName("Deve rejeitar senha nula, vazia, em branco ou menor que 6 caracteres")
    void deveRejeitarSenhaInvalida(String senhaInvalida) {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setSenha(senhaInvalida));
    }

    @Test
    @DisplayName("Deve aceitar senha no limite mínimo de 6 caracteres")
    void deveAceitarSenhaNoLimiteMinimo() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setSenha("123456");
        assertEquals("123456", pessoa.getSenha());
    }

    //role

    @Test
    @DisplayName("Deve aceitar role válida")
    void deveAceitarRoleValida() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setRole(Role.ADMIN);
        assertEquals(Role.ADMIN, pessoa.getRole());
    }

    @Test
    @DisplayName("Deve rejeitar role nula")
    void deveRejeitarRoleNula() {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setRole(null));
    }

    //endereco

    @Test
    @DisplayName("Deve aceitar endereço válido")
    void deveAceitarEnderecoValido() {
        PessoasEntity pessoa = novaPessoa();
        EnderecosEntity endereco = enderecoValido();
        pessoa.setEndereco(endereco);
        assertEquals(endereco, pessoa.getEndereco());
    }

    @Test
    @DisplayName("Deve rejeitar endereço nulo")
    void deveRejeitarEnderecoNulo() {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setEndereco(null));
    }

    //data cadastro

    @Test
    @DisplayName("Deve aceitar data de cadastro atual")
    void deveAceitarDataCadastroAtual() {
        PessoasEntity pessoa = novaPessoa();
        LocalDateTime agora = LocalDateTime.now();
        pessoa.setData_Cadastro(agora);
        assertEquals(agora, pessoa.getData_Cadastro());
    }

    @Test
    @DisplayName("Deve rejeitar data de cadastro nula")
    void deveRejeitarDataCadastroNula() {
        PessoasEntity pessoa = novaPessoa();
        assertThrows(IllegalArgumentException.class, () -> pessoa.setData_Cadastro(null));
    }

    @Test
    @DisplayName("Deve rejeitar data de cadastro futura")
    void deveRejeitarDataCadastroFutura() {
        PessoasEntity pessoa = novaPessoa();
        LocalDateTime futura = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> pessoa.setData_Cadastro(futura));
    }

    // data atualizacao

    @Test
    @DisplayName("Deve aceitar data de atualização nula, por ser opcional")
    void deveAceitarDataAtualizacaoNula() {
        PessoasEntity pessoa = novaPessoa();
        pessoa.setData_Atualizacao(null);
        assertNull(pessoa.getData_Atualizacao());
    }

    @Test
    @DisplayName("Deve aceitar data de atualização atual ou passada")
    void deveAceitarDataAtualizacaoValida() {
        PessoasEntity pessoa = novaPessoa();
        LocalDateTime data = LocalDateTime.now().minusDays(1);
        pessoa.setData_Atualizacao(data);
        assertEquals(data, pessoa.getData_Atualizacao());
    }

    @Test
    @DisplayName("Deve rejeitar data de atualização futura")
    void deveRejeitarDataAtualizacaoFutura() {
        PessoasEntity pessoa = novaPessoa();
        LocalDateTime futura = LocalDateTime.now().plusDays(1);
        assertThrows(IllegalArgumentException.class, () -> pessoa.setData_Atualizacao(futura));
    }

    //construtor

    @Test
    @DisplayName("Construtor deve preencher todos os campos quando os dados são válidos")
    void construtorDevePreencherCamposValidos() {
        EnderecosEntity endereco = enderecoValido();
        LocalDate dataNascimento = LocalDate.of(1995, 3, 10);

        PessoasEntity pessoa = new PessoasEntity(
                "12345678901", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, endereco, null);

        assertEquals("12345678901", pessoa.getCpf());
        assertEquals("Maria da Silva", pessoa.getNome());
        assertTrue(pessoa.isAtivo());
        assertEquals(dataNascimento, pessoa.getData_Nascimento());
        assertEquals("11999999999", pessoa.getTelefone());
        assertEquals("maria.silva@exemplo.com", pessoa.getEmail());
        assertEquals("senha123", pessoa.getSenha());
        assertEquals(Role.ADMIN, pessoa.getRole());
        assertEquals(endereco, pessoa.getEndereco());
        assertNotNull(pessoa.getData_Cadastro());
        assertNull(pessoa.getData_Atualizacao());
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando um campo obrigatório é inválido")
    void construtorDevePropagarExcecaoComDadoInvalido() {
        EnderecosEntity endereco = enderecoValido();
        LocalDate dataNascimento = LocalDate.of(1995, 3, 10);

        assertThrows(IllegalArgumentException.class, () -> new PessoasEntity(
                "cpf-invalido", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, endereco, null));
    }

    @Test
    @DisplayName("Construtor deve propagar exceção quando o endereço é nulo")
    void construtorDevePropagarExcecaoComEnderecoNulo() {
        LocalDate dataNascimento = LocalDate.of(1995, 3, 10);

        assertThrows(IllegalArgumentException.class, () -> new PessoasEntity(
                "12345678901", "Maria da Silva", true, dataNascimento,
                "11999999999", "maria.silva@exemplo.com", "senha123", Role.ADMIN, null, null));
    }
}
