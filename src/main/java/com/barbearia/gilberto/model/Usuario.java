package com.barbearia.gilberto.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table (name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {


    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false , length = 250)
    private String nome;

    @Column (nullable = false , unique = true , length = 250)
    private String email;

    @Column(length = 20)
    private String telefone;

    @JsonIgnore
    @Column (name = "senha_hash" ,nullable = false , length = 250)
    private  String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false)
    private Perfil perfil = Perfil.CLIENTE;

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

}
