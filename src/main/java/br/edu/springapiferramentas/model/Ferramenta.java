package br.edu.springapiferramentas.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Table(name = "Ferramentas")
public class Ferramenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Informe a categoria da ferramenta")
    @Enumerated(EnumType.STRING)
    private CategoriaFerramenta categoria;

    @NotBlank(message = "Informe o nome")
    @Size(min = 2, max = 80, message = "O nome deve conter de 2 a 80 caracteres")
    @Column(nullable = false, length = 80)
    private String nome;

    @NotNull(message = "Informe o valor da diária")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    private BigDecimal valorDiaria;

    @NotNull(message = "A quantidade em estoque é obrigatória")
    @PositiveOrZero(message = "A quantidade não pode ser negativa")
    private Integer estoque;

    public boolean temEstoque() {
        return estoque != null && estoque > 0;
    }

    public void emprestar() {
        estoque--;
    }

    public void devolver() {
        estoque++;
    }

}
