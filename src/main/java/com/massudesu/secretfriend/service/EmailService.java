package com.massudesu.secretfriend.service;

import com.massudesu.secretfriend.model.Participant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.from:${spring.mail.username}}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    public void sendDrawResult(Participant giver, Participant receiver) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(giver.email());
        message.setSubject("🎁 Seu amigo secreto foi sorteado!");
        message.setText("""
                Olá, %s!

                O sorteio do amigo secreto foi realizado e você tirou:

                %s

                Guarde segredo e capriche no presente! 🎁
                """.formatted(giver.name(), receiver.name()));
        mailSender.send(message);
    }
}
