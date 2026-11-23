package br.edu.springapiferramentas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o login")
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @NotBlank(message = "Informe a senha")
    @Column(nullable = false)
    private String senha;

    @NotNull(message = "Informe o papel do usuário")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Papel papel;

}
