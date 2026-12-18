package com.academia.demo.service;

import com.academia.demo.repository.FuncionárioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Implementação que o Spring Security usa pra buscar o usuário no banco durante
// o login. Precisa de @Service pra virar bean - sem isso o Spring Boot não acha
// nenhum UserDetailsService customizado e cai no usuário padrão em memória.
@Service
public class CustomUserDetailService implements UserDetailsService {

    private final FuncionárioRepository funcionarioRepository;

    public CustomUserDetailService(FuncionárioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // "username" aqui é o cpf: PessoasEntity.getUsername() retorna o cpf, então o
        // login é feito por cpf, não por email.
        return funcionarioRepository.findByCpf(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }
}
