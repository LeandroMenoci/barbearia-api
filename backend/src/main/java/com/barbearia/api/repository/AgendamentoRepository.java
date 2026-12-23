package com.barbearia.api.repository;

import com.barbearia.api.model.Agendamento;
import com.barbearia.api.model.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Existe algum agendamento ATIVO deste barbeiro que se sobrepõe ao intervalo [inicio, fim]?
    // Regra de sobreposição: existente.inicio < fim E existente.fim > inicio
    // Filtramos pelo status para que agendamentos CANCELADOS liberem o horário
    @Query("""
        SELECT COUNT(a) > 0
        FROM Agendamento a
        WHERE a.barbeiro.id = :barbeiroId
          AND a.status = :status
          AND a.id <> :idIgnorado
          AND a.dataHoraInicio < :fim
          AND a.dataHoraFim > :inicio
        """)
    boolean existeConflitoBarbeiro(@Param("barbeiroId") Long barbeiroId,
                                   @Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim,
                                   @Param("status") StatusAgendamento status,
                                   @Param("idIgnorado") Long idIgnorado);

    // Mesma lógica, mas para o CLIENTE (ele não pode estar em dois agendamentos ao mesmo tempo).
    @Query("""
        SELECT COUNT(a) > 0
        FROM Agendamento a
        WHERE a.cliente.id = :clienteId
          AND a.status = :status
          AND a.id <> :idIgnorado
          AND a.dataHoraInicio < :fim
          AND a.dataHoraFim > :inicio
        """)
    boolean existeConflitoCliente(@Param("clienteId") Long clienteId,
                                  @Param("inicio") LocalDateTime inicio,
                                  @Param("fim") LocalDateTime fim,
                                  @Param("status") StatusAgendamento status,
                                  @Param("idIgnorado") Long idIgnorado);

    // Lista tudo já trazendo cliente, barbeiro e serviço NA MESMA consulta (JOIN FETCH)
    // Sem isso, o Hibernate faria 1 consulta para a lista + 3 consultas POR agendamento
    // pra montar o DTO. Isso é o famoso problema do "N+1"
    @Query("""
            SELECT a FROM Agendamento a
            JOIN FETCH a.cliente
            JOIN FETCH a.barbeiro
            JOIN FETCH a.servico
            ORDER BY a.dataHoraInicio
            """)
    List<Agendamento> listarTodos();
}
