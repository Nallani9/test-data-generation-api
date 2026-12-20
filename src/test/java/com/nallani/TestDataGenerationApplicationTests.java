package com.nallani;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class TestDataGenerationApplicationTests {
    @TempDir static Path folder;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("generator.output-file", () -> folder.resolve("users.jsonl").toString());
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void onlyReturnsRequestedRecordsAndPersistsEveryRecordOnce() throws Exception {
        Path output = folder.resolve("users.jsonl");
        int previous = Files.exists(output) ? Files.readAllLines(output).size() : 0;
        mvc.perform(get("/user").param("count", "3"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].username").isString());

        mvc.perform(get("/user/"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.address.postalCode").value(org.hamcrest.Matchers.matchesPattern("[0-9]{5}")))
                .andExpect(jsonPath("$.dateOfBirth").value(org.hamcrest.Matchers.matchesPattern("[0-9]{2}/[0-9]{2}/[0-9]{4}")))
                .andExpect(jsonPath("$.fullName.firstName").isString());
        assertThat(Files.readAllLines(output)).hasSize(previous + 4);
    }

    @Test
    void rejectsNonPositiveCount() throws Exception {
        mvc.perform(get("/user").param("count", "0")).andExpect(status().isBadRequest());
    }

    @Test
    void usernamesAreUniqueWithinTheLargestSupportedBatch() throws Exception {
        byte[] json = mvc.perform(get("/user").param("count", "10000"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsByteArray();
        var users = mapper.readTree(json);
        var names = new HashSet<String>();
        users.forEach(user -> names.add(user.get("username").asText()));
        assertThat(names.size()).isEqualTo(10_000);
    }
}
