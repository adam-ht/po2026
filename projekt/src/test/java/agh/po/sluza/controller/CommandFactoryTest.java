package agh.po.sluza.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandFactoryTest {
    private final CommandFactory factory = new CommandFactory();

    @Test
    void createReturnsCommandForEachKeyword() {
        assertInstanceOf(PauseCommand.class, factory.create("pause").orElseThrow());
        assertInstanceOf(ResumeCommand.class, factory.create("resume").orElseThrow());
        assertInstanceOf(ShowStatsCommand.class, factory.create("stats").orElseThrow());
        assertInstanceOf(HelpCommand.class, factory.create("help").orElseThrow());
        assertInstanceOf(QuitCommand.class, factory.create("quit").orElseThrow());
        assertInstanceOf(AddShipCommand.class, factory.create("add up cargo").orElseThrow());
    }

    @Test
    void createIgnoresCaseAndExtraSpaces() {
        assertInstanceOf(AddShipCommand.class, factory.create("  ADD  Down   Barge ").orElseThrow());
    }

    @Test
    void createReturnsEmptyForInvalidInput() {
        for (String line : new String[]{"", "abc", "pause now", "add", "add up", "add left cargo", "add up tank", "add up cargo 2"}) {
            assertTrue(factory.create(line).isEmpty(), line);
        }
    }
}
