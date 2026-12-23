package com.barbearia.api.repository;

import com.barbearia.api.model.Barbeiro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BarbeiroRepository extends JpaRepository<Barbeiro, Long> {

    //SELECT .... WHERE ativo = true
    List<Barbeiro> findByAtivoTrue();

    // SELECT ... WHERE id = ? AND ativo = true
    Optional<Barbeiro> findByIdAndAtivoTrue(Long id);
}
