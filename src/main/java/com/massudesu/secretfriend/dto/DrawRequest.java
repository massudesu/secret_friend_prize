package com.massudesu.secretfriend.dto;

import com.massudesu.secretfriend.model.Participant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record DrawRequest(
        @NotNull(message = "Informe os participantes")
        @Size(min = 3, message = "São necessários pelo menos 3 participantes")
        List<@Valid Participant> participants
) {
}
