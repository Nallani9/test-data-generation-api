package com.nallani.service.rest;

import com.nallani.model.Registration;
import com.nallani.service.RegistrationGenerator;
import com.nallani.service.RegistrationLog;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class RegistrationController {
    private final RegistrationGenerator generator;
    private final RegistrationLog log;

    public RegistrationController(RegistrationGenerator generator, RegistrationLog log) {
        this.generator = generator;
        this.log = log;
    }

    @GetMapping({"/user", "/user/"})
    @ResponseStatus(HttpStatus.CREATED)
    public Object generate(@RequestParam(defaultValue = "1") int count) throws IOException {
        if (count < 1 || count > 10_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Count must be between 1 and 10000.");
        }
        List<Registration> users = generator.generate(count);
        log.append(users);
        return count == 1 ? users.getFirst() : users;
    }
}
