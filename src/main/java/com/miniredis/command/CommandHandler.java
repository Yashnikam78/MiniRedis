package com.miniredis.command;

import com.miniredis.storage.InMemoryStore;

public class CommandHandler {

    private final InMemoryStore store;

    public CommandHandler(InMemoryStore store) {
        this.store = store;
    }

    public String handle(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "ERR empty command";
        }

        String[] parts = command.trim().split("\\s+", 3);

        String operation = parts[0].toUpperCase();

        switch (operation) {

            case "PING":
                return "PONG";

            case "SET":

                if (parts.length < 3) {
                    return "ERR wrong number of arguments";
                }

                String key = parts[1];
                String value = parts[2];

                store.set(key, value);

                return "OK";

            case "GET":

                if (parts.length < 2) {
                    return "ERR wrong number of arguments";
                }

                key = parts[1];

                String result = store.get(key);

                return result == null ? "(nil)" : result;

            case "DEL":

                if (parts.length < 2) {
                    return "ERR wrong number of arguments";
                }

                key = parts[1];

                store.delete(key);

                return "OK";

            case "EXPIRE":

                if (parts.length < 3) {
                    return "ERR wrong number of arguments";
                }

                key = parts[1];

                long seconds;

                try {
                    seconds = Long.parseLong(parts[2]);
                } catch (NumberFormatException e) {
                    return "ERR invalid expiration time";
                }

                boolean expired = store.expire(key, seconds);

                return expired ? "OK" : "(nil)";


            case "EXISTS":

                if (parts.length < 2) {
                    return "ERR wrong number of arguments";
                }

                key = parts[1];

                return String.valueOf(store.exists(key));

            default:
                return "ERR unknown command";
        }
    }
}