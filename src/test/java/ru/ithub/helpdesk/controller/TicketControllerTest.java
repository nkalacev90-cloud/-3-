
package ru.ithub.helpdesk.controller;

import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import ru.ithub.helpdesk.config.AppConfig;

import static org.junit.jupiter.api.Assertions.*;

class TicketControllerTest {

    @Test
    void createTicketReturns201() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String json = """
                    {
                      "title": "Не работает компьютер",
                      "description": "Компьютер не включается",
                      "category": "TECHNICAL_PROBLEM",
                      "author": "Rostislav"
                    }
                    """;

            var response = client.post("/api/tickets", json);

            assertEquals(201, response.code());
            assertTrue(response.body().string().contains("Не работает компьютер"));
        });
    }

    @Test
    void getTicketsReturns200() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.get("/api/tickets");

            assertEquals(200, response.code());
        });
    }

    @Test
    void getUnknownTicketReturns404() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.get("/api/tickets/99999");

            assertEquals(404, response.code());
        });
    }

    @Test
    void getTicketWithInvalidIdReturns400() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.get("/api/tickets/abc");

            assertEquals(400, response.code());
        });
    }

    @Test
    void createTicketWithEmptyTitleReturns400() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String json = """
                    {
                      "title": "",
                      "description": "Описание",
                      "category": "TECHNICAL_PROBLEM",
                      "author": "Rostislav"
                    }
                    """;

            var response = client.post("/api/tickets", json);

            assertEquals(400, response.code());
        });
    }

    @Test
    void filterWithInvalidStatusReturns400() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.get("/api/tickets?status=UNKNOWN");

            assertEquals(400, response.code());
        });
    }

    @Test
    void getTicketHistoryReturns200() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String json = """
                    {
                      "title": "Тестовая заявка",
                      "description": "Описание",
                      "category": "ACCESS",
                      "author": "Rostislav"
                    }
                    """;

            var created = client.post("/api/tickets", json);
            assertEquals(201, created.code());

            var history = client.get("/api/tickets/1/history");

            assertEquals(200, history.code());
        });
    }


    @Test
    void changeTicketStatusReturns200() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String ticketJson = """
                {
                  "title": "Тестовая заявка",
                  "description": "Описание",
                  "category": "ACCESS",
                  "author": "Rostislav"
                }
                """;

            client.post("/api/tickets", ticketJson);

            String statusJson = """
                {
                  "status": "IN_PROGRESS",
                  "changedBy": "QA"
                }
                """;

            var response = client.patch("/api/tickets/1/status", statusJson);

            assertEquals(200, response.code());
            assertTrue(response.body().string().contains("IN_PROGRESS"));
        });
    }

    @Test
    void changeTicketStatusWithInvalidTransitionReturns409() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String ticketJson = """
                {
                  "title": "Тестовая заявка",
                  "description": "Описание",
                  "category": "ACCESS",
                  "author": "Rostislav"
                }
                """;

            client.post("/api/tickets", ticketJson);

            String statusJson = """
                {
                  "status": "RESOLVED",
                  "changedBy": "QA"
                }
                """;

            var response = client.patch("/api/tickets/1/status", statusJson);

            assertEquals(409, response.code());
        });
    }

    @Test
    void assignTicketReturns200() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String ticketJson = """
                {
                  "title": "Тестовая заявка",
                  "description": "Описание",
                  "category": "ACCESS",
                  "author": "Rostislav"
                }
                """;

            client.post("/api/tickets", ticketJson);

            String assignJson = """
                {
                  "assignee": "Anna",
                  "changedBy": "QA"
                }
                """;

            var response = client.patch("/api/tickets/1/assignee", assignJson);

            assertEquals(200, response.code());
            assertTrue(response.body().string().contains("Anna"));
        });
    }

    @Test
    void filterTicketsByStatusReturnsMatchingTicket() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String ticketJson = """
                {
                  "title": "Заявка для фильтрации",
                  "description": "Описание",
                  "category": "ACCESS",
                  "author": "Rostislav"
                }
                """;

            client.post("/api/tickets", ticketJson);

            var response = client.get("/api/tickets?status=new");

            assertEquals(200, response.code());
            assertTrue(response.body().string().contains("Заявка для фильтрации"));
        });
    }

    @Test
    void filterTicketsWithInvalidCategoryReturns400() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.get("/api/tickets?category=UNKNOWN");

            assertEquals(400, response.code());
        });
    }

    @Test
    void createTicketWithInvalidJsonReturns400() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            var response = client.post("/api/tickets", "{ invalid json");

            assertEquals(400, response.code());
        });
    }

    @Test
    void historyContainsInitialStatusChange() {
        JavalinTest.test(AppConfig.createApp(), (server, client) -> {
            String ticketJson = """
                {
                  "title": "Заявка для истории",
                  "description": "Описание",
                  "category": "ACCESS",
                  "author": "Rostislav"
                }
                """;

            client.post("/api/tickets", ticketJson);

            var response = client.get("/api/tickets/1/history");

            assertEquals(200, response.code());

            String body = response.body().string();

            assertTrue(body.contains("status"));
            assertTrue(body.contains("NEW"));
        });
    }

}
