package com.barbearia.api.repository;

import com.barbearia.api.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

// Só os métodos prontos do JpaRepository já bastam aqui
public interface ServicoRepository extends JpaRepository<Servico, Long> {
}
