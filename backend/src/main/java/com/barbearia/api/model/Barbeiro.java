package com.barbearia.api.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "barbeiros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Barbeiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 20)
    private String telefone;

    // Em vez de apagar um barbeiro (e quebrar o histórico de agendamentos),
    // apenas o marcamos como inativo. Isso se chama "exclusão lógica".
    @Column(nullable = false)
    private boolean ativo = true;
}
