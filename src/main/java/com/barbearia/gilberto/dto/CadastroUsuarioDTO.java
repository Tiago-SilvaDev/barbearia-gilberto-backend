package com.barbearia.gilberto.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CadastroUsuarioDTO {

    private String nomeCompleto;
    private String email;
    private String telefone;
    private String senhaHash;
}