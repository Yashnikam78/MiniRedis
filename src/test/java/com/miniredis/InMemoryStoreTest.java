package com.miniredis;

import com.miniredis.storage.InMemoryStore;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InMemoryStoreTest {
    @Test
     void shouldStoreAndRetrieveValue(){
        InMemoryStore store = new InMemoryStore();

        store.set("name","Yash");
        String result = store.get("name");
        assertEquals("Yash", result);
    }

    @Test
    void shouldReturnNullForMissingKey() {

        InMemoryStore store = new InMemoryStore();

        String result = store.get("unknown");

        assertEquals(null, result);
    }

    @Test
    void shouldDeleteKey() {

        InMemoryStore store = new InMemoryStore();

        store.set("name", "Yash");

        store.delete("name");

        assertEquals(null, store.get("name"));
    }

    @Test
    void shouldCheckIfKeyExists() {

        InMemoryStore store = new InMemoryStore();

        store.set("name", "Yash");

        assertEquals(true, store.exists("name"));
        assertEquals(false, store.exists("unknown"));
    }

    @Test
    void shouldExpireKey() throws InterruptedException {

        InMemoryStore store = new InMemoryStore();

        store.set("name", "Yash");

        store.expire("name", 1);

        assertEquals("Yash", store.get("name"));

        Thread.sleep(1100);

        assertEquals(null, store.get("name"));
    }
}
