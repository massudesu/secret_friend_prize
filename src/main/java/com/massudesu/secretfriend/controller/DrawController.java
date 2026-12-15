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
        emailService.validateConfigured();

        Map<Participant, Participant> result = drawService.draw(request.participants());
        int sent = 0;
        try {
            for (Map.Entry<Participant, Participant> entry : result.entrySet()) {
                emailService.sendDrawResult(entry.getKey(), entry.getValue());
                sent++;
            }
        } catch (RuntimeException ex) {
            // SMTP não é transacional: se falhar no meio, parte dos
            // participantes já recebeu o resultado deste sorteio.
            // A mensagem precisa dizer quantos foram, porque sortear de
            // novo geraria resultados conflitantes para quem já recebeu.
            if (sent == 0) {
                throw new IllegalStateException(
                        "Nenhum e-mail foi enviado. Verifique a configuração de e-mail e tente novamente.", ex);
            }
            throw new IllegalStateException(
                    sent + " de " + result.size() + " e-mails foram enviados antes do erro. "
                            + "Não sorteie de novo sem avisar os participantes: quem já recebeu "
                            + "ficaria com dois resultados diferentes.", ex);
        }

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
