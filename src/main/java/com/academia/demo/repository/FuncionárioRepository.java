package com.academia.demo.repository;

import com.academia.demo.data.FuncionarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionárioRepository extends JpaRepository<FuncionarioEntity, String> {
}
