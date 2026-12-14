package com.massudesu.secretfriend.controller;

import com.massudesu.secretfriend.dto.DrawRequest;
import com.massudesu.secretfriend.model.Participant;
import com.massudesu.secretfriend.service.DrawService;
import com.massudesu.secretfriend.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/draw")
public class DrawController {

    private final DrawService drawService;
    private final EmailService emailService;

    public DrawController(DrawService drawService, EmailService emailService) {
        this.drawService = drawService;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> draw(@Valid @RequestBody DrawRequest request) {
        validateUnique(request);

        Map<Participant, Participant> result = drawService.draw(request.participants());
        result.forEach(emailService::sendDrawResult);

        // O resultado nunca volta para a tela: cada pessoa recebe
        // apenas o nome que tirou, no próprio e-mail.
        return ResponseEntity.ok(Map.of(
                "message", "Sorteio realizado! Cada participante recebeu o resultado por e-mail.",
                "participants", request.participants().size()
        ));
    }

    private void validateUnique(DrawRequest request) {
        Set<String> emails = new HashSet<>();
        Set<String> names = new HashSet<>();
        for (Participant participant : request.participants()) {
            if (!emails.add(participant.email().toLowerCase())) {
                throw new IllegalArgumentException("E-mail duplicado: " + participant.email());
            }
            if (!names.add(participant.name().toLowerCase())) {
                throw new IllegalArgumentException("Nome duplicado: " + participant.name());
            }
        }
    }
}
