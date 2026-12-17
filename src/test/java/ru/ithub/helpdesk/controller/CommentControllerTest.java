
package ru.ithub.helpdesk.controller;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import ru.ithub.helpdesk.config.AppConfig;

import static org.junit.jupiter.api.Assertions.*;

class CommentControllerTest {

    private static final String TICKET_JSON = """
            {
                "title": "Test ticket",
                "description": "Test description",
                "category": "TECHNICAL_PROBLEM",
                "author": "Anna"
            }
            """;

    private static final String COMMENT_JSON = """
            {
                "author": "Anna",
                "text": "Please check this problem"
            }
            """;

    private void createTicket(Javalin app) {
        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);
        });
    }

    @Test
    void createCommentReturns201() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);

            var response = client.post(
                    "/api/tickets/1/comments",
                    COMMENT_JSON
            );

            assertEquals(201, response.code());
            assertTrue(response.body().string().contains("Please check this problem"));
        });
    }

    @Test
    void getCommentsReturns200() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);

            var response = client.get("/api/tickets/1/comments");

            assertEquals(200, response.code());
            assertEquals("[]", response.body().string());
        });
    }

    @Test
    void getCommentsReturnsCreatedComment() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);
            client.post("/api/tickets/1/comments", COMMENT_JSON);

            var response = client.get("/api/tickets/1/comments");

            assertEquals(200, response.code());
            assertTrue(response.body().string().contains("Please check this problem"));
        });
    }

    @Test
    void createCommentWithEmptyTextReturns400() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);

            var response = client.post(
                    "/api/tickets/1/comments",
                    """
                    {
                        "author": "Anna",
                        "text": ""
                    }
                    """
            );

            assertEquals(400, response.code());
        });
    }

    @Test
    void createCommentWithEmptyAuthorReturns400() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            client.post("/api/tickets", TICKET_JSON);

            var response = client.post(
                    "/api/tickets/1/comments",
                    """
                    {
                        "author": "",
                        "text": "Some comment"
                    }
                    """
            );

            assertEquals(400, response.code());
        });
    }

    @Test
    void createCommentForUnknownTicketReturns404() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            var response = client.post(
                    "/api/tickets/999/comments",
                    COMMENT_JSON
            );

            assertEquals(404, response.code());
        });
    }

    @Test
    void getCommentsForUnknownTicketReturns404() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/api/tickets/999/comments");

            assertEquals(404, response.code());
        });
    }

    @Test
    void createCommentWithInvalidIdReturns400() {
        Javalin app = AppConfig.createApp();

        JavalinTest.test(app, (server, client) -> {
            var response = client.post(
                    "/api/tickets/abc/comments",
                    COMMENT_JSON
            );

            assertEquals(400, response.code());
        });
    }
}
