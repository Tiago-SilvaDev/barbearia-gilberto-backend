package com.barbearia.gilberto.model;

import jakarta.persistence.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Cadastro {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column (name = "nome" , length = 100 , nullable = false)
    private String nomeCompleto;

    @Column (length = 20)
    private String telefone;

    @Column(name = "email" , nullable = false)
    private String email;

    @Column(name = "senha_hash" , nullable = false)
    private String senhaHash;
}
