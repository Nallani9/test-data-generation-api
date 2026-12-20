package com.nallani.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nallani.model.Registration;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RegistrationLog {
    private final ObjectMapper mapper;
    private final Path output;

    public RegistrationLog(ObjectMapper mapper, @Value("${generator.output-file}") Path output) {
        this.mapper = mapper;
        this.output = output;
    }

    public synchronized void append(List<Registration> records) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            for (Registration record : records) {
                writer.write(mapper.writeValueAsString(record));
                writer.newLine();
            }
        }
    }
}
