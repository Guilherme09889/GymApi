package com.academia.demo.service;

import com.academia.demo.DTOS.funcionários.CriarFuncionario;
import com.academia.demo.data.EnderecosEntity;
import com.academia.demo.data.FuncionarioEntity;
import com.academia.demo.repository.FuncionárioRepository;
import org.springframework.stereotype.Service;

@Service
public class FuncionarioService {

    private final FuncionárioRepository funcionarioRepository;
    private final EnderecosService endServ;

    public FuncionarioService(FuncionárioRepository funcionarioRepository, EnderecosService endServ) {
        this.funcionarioRepository = funcionarioRepository;
        this.endServ = endServ;
    }

    public String criar(CriarFuncionario dto){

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

}
