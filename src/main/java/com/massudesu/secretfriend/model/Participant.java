package com.massudesu.secretfriend.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record Participant(
        @NotBlank(message = "O nome é obrigatório") String name,
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Informe um e-mail válido") String email
) {
}
