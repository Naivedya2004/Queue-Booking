package com.chargeonthego.evqueue.util;

import com.chargeonthego.evqueue.domain.QueueEntry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.*;
import java.util.List;

@Component
public class JsonDb {

    private final ObjectMapper mapper = new ObjectMapper();
    private List<QueueEntry> entries;

    @PostConstruct
    public void init() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("queue-db.json")) {
            entries = mapper.readValue(is, new TypeReference<List<QueueEntry>>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<QueueEntry> getAll() {
        return entries;
    }

    public void saveAll() {
        try (Writer writer = new FileWriter("src/main/resources/queue-db.json")) {
            mapper.writerWithDefaultPrettyPrinter().writeValue(writer, entries);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Other CRUD methods as needed...
}

