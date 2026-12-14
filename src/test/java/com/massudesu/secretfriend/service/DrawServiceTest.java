package com.massudesu.secretfriend.service;

import com.massudesu.secretfriend.model.Participant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DrawServiceTest {

    private final DrawService drawService = new DrawService();

    @Test
    void nobodyDrawsThemselvesAndEveryoneIsDrawnOnce() {
        List<Participant> participants = List.of(
                new Participant("Nicolas", "nicolas@email.com"),
                new Participant("Ana", "ana@email.com"),
                new Participant("Bruno", "bruno@email.com"),
                new Participant("Carla", "carla@email.com")
        );

        for (int i = 0; i < 100; i++) {
            Map<Participant, Participant> result = drawService.draw(participants);

            result.forEach((giver, receiver) -> assertNotEquals(giver, receiver));

            Set<Participant> receivers = result.values().stream().collect(Collectors.toSet());
            assertEquals(participants.size(), receivers.size());
        }
    }

    @Test
    void requiresAtLeastThreeParticipants() {
        List<Participant> participants = List.of(
                new Participant("Nicolas", "nicolas@email.com"),
                new Participant("Ana", "ana@email.com")
        );

        assertThrows(IllegalArgumentException.class, () -> drawService.draw(participants));
    }
}
