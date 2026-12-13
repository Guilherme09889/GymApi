package com.academia.demo.service;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;
import com.academia.demo.data.EnderecosEntity;
import org.springframework.stereotype.Service;

@Service
public class EnderecosService {

    public EnderecosEntity construir(EnderecosDtos dto){

        EnderecosEntity end = new EnderecosEntity(
                dto.cep(),
                dto.logradouro(),
                dto.numero(),
                dto.complemento(),
                dto.bairro(),
                dto.cidade(),
                dto.estado()
        );

        return end;

    }

    public EnderecosDtos paraDto(EnderecosEntity entity){

        return new EnderecosDtos(
                entity.getCep(),
                entity.getLogradouro(),
                entity.getNumero(),
                entity.getComplemento(),
                entity.getBairro(),
                entity.getCidade(),
                entity.getEstado()
        );

    }

}
