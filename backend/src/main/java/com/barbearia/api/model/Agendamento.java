package com.barbearia.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MUITOS agendamentos para UM cliente.
    // LAZY: só busca o cliente no banco quando você realmente usar o campo (mais performático).
    // optional = false: todo agendamento precisa ter um cliente.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "barbeiro_id")
    private Barbeiro barbeiro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id")
    private Servico servico;

    // Início do atendimento (data + hora)
    @Column(name = "data_hora_inicio", nullable = false)
    private LocalDateTime dataHoraInicio;

    // Fim do atendimento = início + duração do serviço.
    // Guardar o fim facilita MUITO a checagem de conflito de horários
    @Column(name = "data_hora_fim", nullable = false)
    private LocalDateTime dataHoraFim;

    // STRING grava o texto "AGENDADO" no banco.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status = StatusAgendamento.AGENDADO; // Valor padrão
}
