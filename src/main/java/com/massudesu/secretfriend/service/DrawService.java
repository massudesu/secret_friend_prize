package com.massudesu.secretfriend.service;

import com.massudesu.secretfriend.model.Participant;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class DrawService {

    private final Random random = new Random();

    /**
     * Sorteia um amigo secreto para cada participante.
     * O resultado é uma permutação sem pontos fixos (derangement):
     * ninguém tira a si mesmo e cada pessoa é tirada exatamente uma vez.
     */
    public Map<Participant, Participant> draw(List<Participant> participants) {
        if (participants == null || participants.size() < 3) {
            throw new IllegalArgumentException("São necessários pelo menos 3 participantes");
        }

        List<Participant> shuffled = new ArrayList<>(participants);
        boolean valid;
        do {
            Collections.shuffle(shuffled, random);
            valid = true;
            for (int i = 0; i < participants.size(); i++) {
                if (participants.get(i).equals(shuffled.get(i))) {
                    valid = false;
                    break;
                }
            }
        } while (!valid);

        Map<Participant, Participant> result = new HashMap<>();
        for (int i = 0; i < participants.size(); i++) {
            result.put(participants.get(i), shuffled.get(i));
        }
        return result;
    }
}
