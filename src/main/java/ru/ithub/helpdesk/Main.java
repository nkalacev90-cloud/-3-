package ru.ithub.helpdesk;

import ru.ithub.helpdesk.config.AppConfig;

public class Main {
    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "7070"));
        AppConfig.createApp().start(port);
    }
}
