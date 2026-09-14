package com.miniredis;

import com.miniredis.command.CommandHandler;
import com.miniredis.storage.InMemoryStore;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommandHandlerTest {

    @Test
    void shouldHandleSetAndGet() {

        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        assertEquals("OK", handler.handle("SET name Yash"));
        assertEquals("Yash", handler.handle("GET name"));
    }

    @Test
    void shouldHandleDelete() {

        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        handler.handle("SET name Yash");

        assertEquals("OK", handler.handle("DEL name"));
        assertEquals("(nil)", handler.handle("GET name"));
    }

    @Test
    void shouldHandleExists() {

        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        handler.handle("SET name Yash");

        assertEquals("true", handler.handle("EXISTS name"));
        assertEquals("false", handler.handle("EXISTS unknown"));
    }

    @Test
    void shouldHandlePing() {

        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        assertEquals("PONG", handler.handle("PING"));
    }

    @Test
    void shouldRejectInvalidCommand() {

        InMemoryStore store = new InMemoryStore();
        CommandHandler handler = new CommandHandler(store);

        assertEquals(
                "ERR unknown command",
                handler.handle("HELLO")
        );
    }
}