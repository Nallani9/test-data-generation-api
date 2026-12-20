package com.nallani.service;

import com.nallani.model.Address;
import com.nallani.model.FullName;
import com.nallani.model.Registration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;

@Service
public class RegistrationGenerator {
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final DateTimeFormatter DOB = DateTimeFormatter.ofPattern("MM/dd/uuuu", Locale.ROOT);

    public List<Registration> generate(int count) {
        return Stream.generate(() -> sample(LETTERS, 3).toUpperCase(Locale.ROOT) + sample(DIGITS, 3))
                .distinct().limit(count).map(this::registration).toList();
    }

    private Registration registration(String username) {
        FullName fullName = new FullName(name(9), null, name(7), null);
        Address address = new Address(name(4) + " " + name(7) + " Ave", null, "Richmond", "VA", sample(DIGITS, 5));
        long day = ThreadLocalRandom.current().nextLong(LocalDate.of(1940, 1, 1).toEpochDay(),
                LocalDate.now().minusYears(18).toEpochDay());
        return new Registration(username, sample(LETTERS + DIGITS + "!@#$", 12), LocalDate.ofEpochDay(day).format(DOB),
                fullName, address, sample(LETTERS, 12) + "@example.com", sample(DIGITS, 10));
    }

    private static String name(int length) {
        String value = sample(LETTERS, length);
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String sample(String alphabet, int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return value.toString();
    }
}
