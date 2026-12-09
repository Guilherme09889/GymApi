package com.academia.demo.controller;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;
import com.academia.demo.service.EnderecosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/enderecos")
public class EnderecosController {

    private final EnderecosService enderecosService;

    public EnderecosController(EnderecosService enderecosService) {
        this.enderecosService = enderecosService;
    }

    @PostMapping
    public ResponseEntity<String> criar(@RequestBody EnderecosDtos dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enderecosService.criar(dto));
    }

}
