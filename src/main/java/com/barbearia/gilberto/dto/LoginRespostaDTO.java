package com.barbearia.gilberto.dto;

import com.barbearia.gilberto.model.Perfil;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRespostaDTO {

    private String token;
    private Integer id;
    private String nome;
    private String email;
    private Perfil perfil;
}
