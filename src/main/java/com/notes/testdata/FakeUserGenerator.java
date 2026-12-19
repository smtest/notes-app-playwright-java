package com.notes.testdata;

import com.github.javafaker.Faker;
import com.notes.config.FrameworkConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class FakeUserGenerator {
    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private FakeUserGenerator() {
    }

    private static Faker faker() {
        return FAKER.get();
    }

    public static User generate() {
        String firstName = faker().name().firstName();
        String lastName = faker().name().lastName();
        String uniqueSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String email = (firstName + "." + lastName + "." + uniqueSuffix + "@test.com")
                .replaceAll("[^A-Za-z0-9.@]", "")
                .toLowerCase();

        User user = User.builder()
                .name(firstName + " " + lastName)
                .email(email)
                .password(faker().internet().password(12, 16, true, true, true))
                .phone(faker().number().digits(10))
                .company(faker().company().name())
                .build();
        appendToLog(user);
        return user;
    }

    private static synchronized void appendToLog(User user) {
        Path logFile = Path.of(FrameworkConfig.uiLogFile());
        String entry = "========== " + TIMESTAMP.format(LocalDateTime.now()) + " ==========\n"
                + "NAME    : " + user.getName() + "\n"
                + "EMAIL   : " + user.getEmail() + "\n"
                + "PASSWORD: " + user.getPassword() + "\n"
                + "PHONE   : " + user.getPhone() + "\n"
                + "COMPANY : " + user.getCompany() + "\n\n";
        try {
            Path parent = logFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(logFile, entry, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write generated user to " + logFile, exception);
        }
    }
}
