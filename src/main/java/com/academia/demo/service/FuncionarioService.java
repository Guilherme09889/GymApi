package com.academia.demo.service;

import com.academia.demo.DTOS.funcionários.CriarFuncionario;
import com.academia.demo.DTOS.funcionários.PatchFuncionarios;
import com.academia.demo.data.EnderecosEntity;
import com.academia.demo.data.FuncionarioEntity;
import com.academia.demo.repository.FuncionárioRepository;
import com.academia.demo.utils.PessoasUtils;
import org.springframework.stereotype.Service;

import javax.sound.midi.Patch;

@Service
public class FuncionarioService {

    private final FuncionárioRepository funcionarioRepository;
    private final EnderecosService endServ;

    public FuncionarioService(FuncionárioRepository funcionarioRepository, EnderecosService endServ) {
        this.funcionarioRepository = funcionarioRepository;
        this.endServ = endServ;
    }

    public String criar(CriarFuncionario dto){

        PessoasUtils.validarCpfUnico(funcionarioRepository.findByCpf(dto.cpf()));

        EnderecosEntity endereco = endServ.construir(dto.endereco());

        FuncionarioEntity funcionario = new FuncionarioEntity(
                dto.cpf(),
                dto.nome(),
                dto.ativo(),
                java.time.LocalDate.parse(dto.data_Nascimento()),
                dto.telefone(),
                dto.email(),
                endereco,
                java.time.LocalDateTime.now(),
                dto.cargo()
        );

        funcionarioRepository.save(funcionario);

        return "Funcionário criado com sucesso!";

    }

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

        if(dto.telefone() != null){
            funcionario.setTelefone(dto.telefone());
        }

        if(dto.email() != null){
            funcionario.setEmail(dto.email());
        }

        if(dto.cargo() != null){
            funcionario.setCargo(dto.cargo());
        }

        funcionarioRepository.save(funcionario);

        return "Funcionário modificado com sucesso!";

    }

    public String excluir(Integer id){

        FuncionarioEntity funcionario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        funcionarioRepository.delete(funcionario);

        return "Funcionário excluído com sucesso!";

    }

}
