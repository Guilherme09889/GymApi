package com.academia.demo.controller;

import com.academia.demo.DTOS.Enderecos.EnderecosDtos;
import com.academia.demo.DTOS.funcionários.CriarFuncionario;
import com.academia.demo.DTOS.funcionários.PatchFuncionarios;
import com.academia.demo.config.SecurityConfig;
import com.academia.demo.service.FuncionarioService;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FuncionarioController.class)
@Import(SecurityConfig.class)
class FuncionarioControllerRateLimitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FuncionarioService funcionarioService;

    @Test
    void bloqueiaRequisicoesPostAposExcederOLimite() throws Exception {
        when(funcionarioService.criar(any())).thenReturn("ok");

        String json = objectMapper.writeValueAsString(new CriarFuncionario(
                "12345678900", "Maria", true, "1990-01-01",
                "11999999999", "maria@email.com",
                new EnderecosDtos("00000000", "Rua X", "10", "", "Centro", "Cidade", "SP"),
                "senha123",
                "Analista"
        ));

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void bloqueiaRequisicoesPatchAposExcederOLimite() throws Exception {
        when(funcionarioService.modificar(any(), any())).thenReturn("ok");

        String json = objectMapper.writeValueAsString(new PatchFuncionarios(
                null, "Maria Atualizada", null, null, null, null, null, null
        ));

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(patch("/funcionarios/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(patch("/funcionarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void bloqueiaRequisicoesDeleteAposExcederOLimite() throws Exception {
        when(funcionarioService.excluir(any())).thenReturn("ok");

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(delete("/funcionarios/1"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(delete("/funcionarios/1"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void bloqueiaRequisicoesGetAposExcederOLimite() throws Exception {
        when(funcionarioService.listar(any())).thenReturn(null);

        for (int i = 0; i < 30; i++) {
            mockMvc.perform(get("/funcionarios"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/funcionarios"))
                .andExpect(status().isTooManyRequests());
    }
}
