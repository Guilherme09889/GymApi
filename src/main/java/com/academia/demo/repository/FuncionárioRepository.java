package com.academia.demo.repository;

import com.academia.demo.data.FuncionarioEntity;
import com.academia.demo.data.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FuncionárioRepository extends JpaRepository<FuncionarioEntity, Integer> {
    Optional<FuncionarioEntity> findByCpf(String cpf);
    Optional<FuncionarioEntity> findByTelefone(String telefone);
    Optional<FuncionarioEntity> findByEmail(String email);
    Optional<FuncionarioEntity> findTopByMatriculaStartingWithOrderByMatriculaDesc(String prefixo);

    long countByRole(Role role);
}
