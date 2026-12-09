package com.academia.demo.service;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;
import com.academia.demo.data.EnderecosEntity;
import com.academia.demo.repository.EnderecosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnderecosService {

    private final EnderecosRepository enderecosRepository;

    public EnderecosService(EnderecosRepository enderecosRepository) {
        this.enderecosRepository = enderecosRepository;
    }

    public String criar(EnderecosDtos dto){

        EnderecosEntity endereco = new EnderecosEntity(
                dto.cep(),
                dto.logradouro(),
                dto.numero(),
                dto.complemento(),
                dto.bairro(),
                dto.cidade(),
                dto.estado()
        );

        enderecosRepository.save(endereco);

        return "Endereço criado com sucesso!";

    }

}
