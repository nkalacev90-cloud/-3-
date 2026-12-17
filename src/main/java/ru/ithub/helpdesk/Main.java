package ru.ithub.helpdesk;

import ru.ithub.helpdesk.config.AppConfig;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "7070"));

        Path dataFile = Path.of(System.getenv().getOrDefault("DATA_FILE", "data/helpdesk.json"));

        System.out.println("Файл с данными: " + dataFile.toAbsolutePath());
        AppConfig.createApp(dataFile).start(port);
    }
}
