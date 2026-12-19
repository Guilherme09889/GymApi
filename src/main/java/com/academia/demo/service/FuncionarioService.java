package com.academia.demo.service;

import com.academia.demo.DTOS.PaginaDto;
import com.academia.demo.DTOS.funcionários.CriarFuncionario;
import com.academia.demo.DTOS.funcionários.FuncionarioDto;
import com.academia.demo.DTOS.funcionários.PatchFuncionarios;
import com.academia.demo.data.EnderecosEntity;
import com.academia.demo.data.FuncionarioEntity;
import com.academia.demo.data.Role;
import com.academia.demo.repository.FuncionárioRepository;
import com.academia.demo.utils.PessoasUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class FuncionarioService {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
            "id", "nome", "cargo", "cpf", "ativo", "data_Nascimento", "data_Cadastro", "data_Atualizacao"
    );

    private final FuncionárioRepository funcionarioRepository;
    private final EnderecosService endServ;
    private final PasswordEncoder passwordEncoder;

    public FuncionarioService(FuncionárioRepository funcionarioRepository,
                              EnderecosService endServ,
                              PasswordEncoder passwordEncoder)
    {
        this.funcionarioRepository = funcionarioRepository;
        this.endServ = endServ;
        this.passwordEncoder = passwordEncoder;
    }

    public String criar(CriarFuncionario dto){

        PessoasUtils.validarCpfUnico(funcionarioRepository.findByCpf(dto.cpf()));
        PessoasUtils.validarTelefoneUnico(funcionarioRepository.findByTelefone(dto.telefone()));
        PessoasUtils.validarEmailUnico(funcionarioRepository.findByEmail(dto.email()));

        EnderecosEntity endereco = endServ.construir(dto.endereco());

        FuncionarioEntity funcionario = new FuncionarioEntity(
                dto.cpf(),
                dto.nome(),
                dto.ativo(),
                java.time.LocalDate.parse(dto.data_Nascimento()),
                dto.telefone(),
                dto.email(),
                passwordEncoder.encode(dto.senha()),
                Role.ADMIN,
                endereco,
                java.time.LocalDateTime.now(),
                dto.cargo(),
                proximoNumeroSequencial()
        );

        funcionarioRepository.save(funcionario);

        return "Funcionário criado com sucesso!";

    }

    // Roda antes do método: só libera se for o próprio id logado, ou se o alvo não
    // for ADMIN. A role ADMIN exigida pra chegar aqui já vem do SecurityConfig.
    @PreAuthorize("@funcionarioAuthorization.podeAlterar(#id, authentication)")
    public String modificar(Integer id, PatchFuncionarios dto){

        if (dto.isEmpty()) {
            throw new IllegalArgumentException("Nenhum campo informado para atualização");
        }

        FuncionarioEntity funcionario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        if(dto.cpf() != null && !dto.cpf().equals(funcionario.getCpf())){
            PessoasUtils.validarCpfUnico(funcionarioRepository.findByCpf(dto.cpf()));
            funcionario.setCpf(dto.cpf());
        }

        if(dto.nome() != null){
            funcionario.setNome(dto.nome());
        }

        if(dto.ativo() != null){
            funcionario.setAtivo(dto.ativo());
        }

        if(dto.data_Nascimento() != null){
            funcionario.setData_Nascimento(java.time.LocalDate.parse(dto.data_Nascimento()));
        }

        if(dto.telefone() != null && !dto.telefone().equals(funcionario.getTelefone())){
            PessoasUtils.validarTelefoneUnico(funcionarioRepository.findByTelefone(dto.telefone()));
            funcionario.setTelefone(dto.telefone());
        }

        if(dto.email() != null && !dto.email().equals(funcionario.getEmail())){
            PessoasUtils.validarEmailUnico(funcionarioRepository.findByEmail(dto.email()));
            funcionario.setEmail(dto.email());
        }

        if(dto.cargo() != null){
            funcionario.setCargo(dto.cargo());
        }

        funcionarioRepository.save(funcionario);

        return "Funcionário modificado com sucesso!";

    }

    @PreAuthorize("@funcionarioAuthorization.podeExcluir(#id, authentication)")
    public String excluir(Integer id){

        FuncionarioEntity funcionario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        funcionarioRepository.delete(funcionario);

        return "Funcionário excluído com sucesso!";

    }

    public PaginaDto<FuncionarioDto> listar(Pageable pageable){

        validarOrdenacao(pageable);

        Page<FuncionarioDto> pagina = funcionarioRepository.findAll(pageable).map(this::paraDto);

        return PaginaDto.de(pagina);

    }

    private Integer proximoNumeroSequencial(){

        String prefixo = "F" + java.time.Year.now() + "-";

        return funcionarioRepository
                .findTopByMatriculaStartingWithOrderByMatriculaDesc(prefixo)
                .map(f -> Integer.parseInt(f.getMatricula().substring(prefixo.length())) + 1)
                .orElse(1);

    }

    private void validarOrdenacao(Pageable pageable){

        pageable.getSort().forEach(order -> {
            if (!CAMPOS_ORDENAVEIS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Campo de ordenação inválido: " + order.getProperty());
            }
        });

    }

    private FuncionarioDto paraDto(FuncionarioEntity funcionario){

        return new FuncionarioDto(
                funcionario.getId(),
                funcionario.getCpf(),
                funcionario.getNome(),
                funcionario.isAtivo(),
                funcionario.getData_Nascimento(),
                funcionario.getTelefone(),
                funcionario.getEmail(),
                endServ.paraDto(funcionario.getEndereco()),
                funcionario.getCargo(),
                funcionario.getData_Cadastro(),
                funcionario.getData_Atualizacao()
        );

    }

}
