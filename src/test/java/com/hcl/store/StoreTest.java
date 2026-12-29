package com.hcl.store;

import java.net.URI;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:h2:mem:catalogtest")
class StoreTest {
    @LocalServerPort int port;
    @Autowired ObjectMapper mapper;
    @Autowired CatalogImport importer;
    private final HttpClient client = HttpClient.newHttpClient();

    private String request(String method, String path, String body, int status) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/products" + path))
            .header("Content-Type", "application/json")
            .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), response.body());
        return response.body();
    }

    @Test
    void catalogLifecycle() throws Exception {
        assertEquals(20, mapper.readTree(request("GET", "", "", 200)).size());
        String first = request("GET", "/1", "", 200);
        assertEquals(120, mapper.readTree(first).at("/rating/count").asInt());
        var product = mapper.readValue(first, Product.class);
        product.title = "Example";
        String body = mapper.writeValueAsString(product);
        long id = mapper.readTree(request("POST", "", body, 201)).get("id").asLong();
        assertTrue(id > 20);
        request("PUT", "/1", body, 200);
        importer.run(null);
        assertEquals("Example", mapper.readTree(request("GET", "/1", "", 200)).get("title").asString());
        request("POST", "", "{}", 400);
        product.rating.count = -1;
        request("PUT", "/1", mapper.writeValueAsString(product), 400);
        request("DELETE", "/" + id, "", 204);
        request("GET", "/" + id, "", 404);
        request("PUT", "/" + id, body, 404);
        request("DELETE", "/" + id, "", 404);
        for (int i = 1; i <= 20; i++) {
            request("DELETE", "/" + i, "", 204);
        }
        importer.run(null);
        assertEquals(0, mapper.readTree(request("GET", "", "", 200)).size());
    }
}
