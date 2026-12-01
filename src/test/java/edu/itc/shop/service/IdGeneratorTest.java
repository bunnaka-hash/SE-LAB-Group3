package edu.itc.shop.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.*;

class IdGeneratorTest {

    // static: JUnit creates a new test instance for every repetition
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();

    private final IdGenerator generator = new IdGenerator();

    @RepeatedTest(value = 200, name = "id {currentRepetition}/{totalRepetitions}")
    void idHasFormatAndIsUnique(RepetitionInfo info) {
        String id = generator.nextOrderId();

        assertTrue(id.matches("ORD-[0-9A-Z]{8}"),
                () -> "bad format '" + id + "' at repetition "
                        + info.getCurrentRepetition() + "/" + info.getTotalRepetitions());

        assertTrue(SEEN.add(id),
                () -> "duplicate id '" + id + "' at repetition "
                        + info.getCurrentRepetition() + "/" + info.getTotalRepetitions());
    }
}
