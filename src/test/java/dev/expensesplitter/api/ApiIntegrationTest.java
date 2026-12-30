package dev.expensesplitter.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "app.jwt.secret=integration-test-secret-of-at-least-32-bytes",
        "spring.datasource.password=unused"
})
@AutoConfigureMockMvc
@Testcontainers
class ApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer database = new PostgreSQLContainer("postgres:17-alpine");

    private static final AtomicInteger CLIENTS = new AtomicInteger();
    private static final String PASSWORD = "integration-test-password";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void refreshTokenWorksOnlyOnceAndReuseRevokesTheSession() throws Exception {
        Account account = account();
        String body = "{\"refreshToken\":\"" + account.refreshToken() + "\"}";

        Result first = call(post("/api/v1/auth/refresh"), null, body);
        Result reuse = call(post("/api/v1/auth/refresh"), null, body);
        Result successor = call(post("/api/v1/auth/refresh"), null,
                "{\"refreshToken\":\"" + first.body().get("refreshToken").asString() + "\"}");

        assertThat(first.status()).isEqualTo(200);
        assertThat(reuse.status()).isEqualTo(401);
        assertThat(successor.status()).isEqualTo(401);
    }

    @Test
    void loggedOutTokenCannotBeRefreshed() throws Exception {
        String body = "{\"refreshToken\":\"" + account().refreshToken() + "\"}";

        assertThat(call(post("/api/v1/auth/logout"), null, body).status()).isEqualTo(204);
        assertThat(call(post("/api/v1/auth/refresh"), null, body).status()).isEqualTo(401);
    }

    @Test
    void badCredentialsAndMissingTokensAreRejected() throws Exception {
        Account account = account();
        String wrong = "{\"email\":\"" + account.email() + "\",\"password\":\"not-the-password\"}";

        assertThat(call(post("/api/v1/auth/login"), null, wrong).status()).isEqualTo(401);
        assertThat(call(get("/api/v1/users/me"), null, null).status()).isEqualTo(401);
        assertThat(call(get("/api/v1/users/me"), account, null).status()).isEqualTo(200);
    }

    @Test
    void outsidersCannotSeeOrChangeAGroup() throws Exception {
        Account owner = account();
        Account member = account();
        Account outsider = account();
        String group = group(owner, member);

        assertThat(call(get(group), outsider, null).status()).isEqualTo(404);
        assertThat(call(get(group + "/balances"), outsider, null).status()).isEqualTo(404);
        assertThat(call(post(group + "/members"), member, "{\"email\":\"" + outsider.email() + "\"}").status())
                .isEqualTo(403);
        assertThat(call(get("/api/v1/groups"), owner, null).body().get("totalItems").asInt()).isEqualTo(1);
    }

    @Test
    void expensesAreIdempotentVersionedAndSettleable() throws Exception {
        Account owner = account();
        Account member = account();
        String group = group(owner, member);
        String expense = expense(owner, 1000, owner, member);
        String key = UUID.randomUUID().toString();

        Result created = call(post(group + "/expenses").header("Idempotency-Key", key), owner, expense);
        Result replayed = call(post(group + "/expenses").header("Idempotency-Key", key), owner, expense);
        Result conflicting = call(post(group + "/expenses").header("Idempotency-Key", key), owner,
                expense(owner, 2000, owner, member));

        assertThat(created.status()).isEqualTo(201);
        assertThat(replayed.body().get("id")).isEqualTo(created.body().get("id"));
        assertThat(conflicting.status()).isEqualTo(409);

        String one = group + "/expenses/" + created.body().get("id").asString();
        String update = "{\"version\":" + created.body().get("version").asLong() + ",\"expense\":"
                + expense(owner, 3000, owner, member) + "}";
        assertThat(call(put(one), owner, update).status()).isEqualTo(200);
        assertThat(call(put(one), owner, update).status()).isEqualTo(409);
        assertThat(call(get(one), member, null).body().get("amountMinor").asLong()).isEqualTo(3000);
        assertThat(call(delete(one), member, null).status()).isEqualTo(403);
        assertThat(call(get(group + "/expenses"), member, null).body().get("totalItems").asInt()).isEqualTo(1);

        JsonNode plan = call(get(group + "/settlement-plan"), member, null).body();
        assertThat(plan.get(0).get("amountMinor").asLong()).isEqualTo(1500);
        assertThat(call(delete(group + "/members/" + member.id()), owner, null).status()).isEqualTo(409);

        String payment = "{\"fromUserId\":\"" + member.id() + "\",\"toUserId\":\"" + owner.id()
                + "\",\"amountMinor\":1500}";
        var responses = Stream.of(1, 2)
                .map(ignored -> CompletableFuture.supplyAsync(() -> pay(group, member, payment)))
                .toList()
                .stream()
                .map(CompletableFuture::join)
                .sorted()
                .toList();

        assertThat(responses).isEqualTo(List.of(201, 409));
        JsonNode settlements = call(get(group + "/settlements"), owner, null).body();
        assertThat(settlements.get("totalItems").asInt()).isEqualTo(1);
        String settlement = group + "/settlements/" + settlements.get("items").get(0).get("id").asString();
        assertThat(call(delete(settlement), member, null).status()).isEqualTo(403);
        assertThat(call(delete(settlement), owner, null).status()).isEqualTo(204);
        assertThat(call(get(group + "/settlement-plan"), owner, null).body().size()).isEqualTo(1);
        assertThat(pay(group, member, payment)).isEqualTo(201);
        assertThat(call(delete(group + "/members/" + member.id()), owner, null).status()).isEqualTo(204);
        assertThat(call(delete(one), owner, null).status()).isEqualTo(409);
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        Account owner = account();
        String group = group(owner);

        assertThat(call(post("/api/v1/groups"), owner, "{\"name\":\"x\",\"currency\":\"ZZZ\"}").status())
                .isEqualTo(400);
        assertThat(call(get("/api/v1/groups").param("size", "101"), owner, null).status()).isEqualTo(400);
        assertThat(call(get("/api/v1/groups").param("page", "2147483647"), owner, null).status()).isEqualTo(400);
        assertThat(call(post(group + "/expenses").header("Idempotency-Key", UUID.randomUUID().toString()), owner,
                expense(owner, 100, owner).replace(":100,", ":10.99,")).status()).isEqualTo(400);
        assertThat(call(post(group + "/expenses"), owner, expense(owner, 100, owner)).status()).isEqualTo(400);
    }

    private int pay(String group, Account payer, String payment) {
        try {
            return call(post(group + "/settlements").header("Idempotency-Key", UUID.randomUUID().toString()), payer,
                    payment).status();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Account account() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        String registration = "{\"email\":\"" + email + "\",\"displayName\":\"Person\",\"password\":\""
                + PASSWORD + "\"}";
        String id = call(post("/api/v1/auth/register"), null, registration).body().get("id").asString();
        JsonNode tokens = call(post("/api/v1/auth/login"), null,
                "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}").body();
        return new Account(id, email, tokens.get("accessToken").asString(), tokens.get("refreshToken").asString());
    }

    private String group(Account owner, Account... members) throws Exception {
        String id = call(post("/api/v1/groups"), owner, "{\"name\":\"Trip\",\"currency\":\"INR\"}")
                .body().get("id").asString();
        String group = "/api/v1/groups/" + id;
        for (Account member : members) {
            call(post(group + "/members"), owner, "{\"email\":\"" + member.email() + "\"}");
        }
        return group;
    }

    private String expense(Account payer, long amount, Account... participants) {
        String shares = String.join(",", Stream.of(participants)
                .map(participant -> "{\"userId\":\"" + participant.id() + "\"}")
                .toList());
        return "{\"paidBy\":\"" + payer.id() + "\",\"description\":\"Dinner\",\"amountMinor\":" + amount
                + ",\"splitType\":\"EQUAL\",\"participants\":[" + shares + "]}";
    }

    private Result call(MockHttpServletRequestBuilder request, Account account, String body) throws Exception {
        String client = "client-" + CLIENTS.incrementAndGet();
        request.with(servletRequest -> {
            servletRequest.setRemoteAddr(client);
            return servletRequest;
        });
        if (account != null) {
            request.header("Authorization", "Bearer " + account.accessToken());
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        var response = mvc.perform(request).andReturn().getResponse();
        String content = response.getContentAsString();
        return new Result(response.getStatus(), content.isEmpty() ? null : json.readTree(content));
    }

    private record Account(String id, String email, String accessToken, String refreshToken) {
    }

    private record Result(int status, JsonNode body) {
    }
}
