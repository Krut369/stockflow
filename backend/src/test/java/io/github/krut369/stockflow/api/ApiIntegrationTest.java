package io.github.krut369.stockflow.api;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = "stockflow.seed.demo-data=false")
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    private String adminToken;

    @BeforeEach
    void signInAsAdmin() throws Exception {
        adminToken = login("admin@stockflow.dev", "admin123");
    }

    @Test
    void protectedEndpointsNeedAToken() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Sign in to continue"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", "admin@stockflow.dev", "password", "nope"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registeredUsersAreStaffAndCannotEditTheCatalogue() throws Exception {
        String email = unique() + "@stockflow.dev";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", email, "password", "password123", "fullName", "Sam"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("STAFF"));

        String staff = login(email, "password123");
        mvc.perform(auth(post("/api/products"), staff).content(body(product(unique()))))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", email, "password", "password123", "fullName", "Sam"))))
                .andExpect(status().isConflict());
    }

    @Test
    void productLifecycleWithStockMovements() throws Exception {
        String sku = unique();
        JsonNode created = read(mvc.perform(auth(post("/api/products"), adminToken).content(body(product(sku))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value(sku.toUpperCase()))
                .andExpect(jsonPath("$.quantity").value(10))
                .andReturn().getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mvc.perform(auth(post("/api/products/" + id + "/movements"), adminToken)
                        .content(body(Map.of("type", "OUT", "quantity", 8))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultingQuantity").value(2));

        mvc.perform(auth(post("/api/products/" + id + "/movements"), adminToken)
                        .content(body(Map.of("type", "OUT", "quantity", 5))))
                .andExpect(status().isConflict());

        mvc.perform(auth(get("/api/products?lowStock=true&search=" + sku), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lowStock").value(true));

        mvc.perform(auth(get("/api/products/" + id + "/movements"), adminToken))
                .andExpect(jsonPath("$.totalElements").value(1));

        mvc.perform(auth(get("/api/dashboard"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentMovements[*].productSku", hasItem(sku.toUpperCase())));

        Map<String, Object> update = product(sku);
        update.put("name", "Renamed");
        update.put("initialQuantity", 999);
        mvc.perform(auth(put("/api/products/" + id), adminToken).content(body(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed"))
                .andExpect(jsonPath("$.quantity").value(2));

        mvc.perform(auth(delete("/api/products/" + id), adminToken)).andExpect(status().isNoContent());
        mvc.perform(auth(get("/api/products/" + id), adminToken)).andExpect(status().isNotFound());
    }

    @Test
    void duplicateSkuAndInvalidInputAreRejected() throws Exception {
        String sku = unique();
        mvc.perform(auth(post("/api/products"), adminToken).content(body(product(sku))))
                .andExpect(status().isCreated());
        mvc.perform(auth(post("/api/products"), adminToken).content(body(product(sku.toLowerCase()))))
                .andExpect(status().isConflict());

        Map<String, Object> invalid = product("bad sku!");
        invalid.put("unitPrice", -1);
        mvc.perform(auth(post("/api/products"), adminToken).content(body(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.sku").exists())
                .andExpect(jsonPath("$.fieldErrors.unitPrice").exists());
    }

    @Test
    void categoryInUseCannotBeDeleted() throws Exception {
        long categoryId = read(mvc.perform(auth(post("/api/categories"), adminToken)
                        .content(body(Map.of("name", "Cat " + unique()))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> p = product(unique());
        p.put("categoryId", categoryId);
        mvc.perform(auth(post("/api/products"), adminToken).content(body(p))).andExpect(status().isCreated());

        mvc.perform(auth(delete("/api/categories/" + categoryId), adminToken)).andExpect(status().isConflict());
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return read(response).get("token").asText();
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private static Map<String, Object> product(String sku) {
        Map<String, Object> p = new java.util.HashMap<>();
        p.put("sku", sku);
        p.put("name", "Test product");
        p.put("unitPrice", 12.5);
        p.put("initialQuantity", 10);
        p.put("reorderLevel", 3);
        return p;
    }

    private static String unique() {
        return "T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String body(Object value) throws Exception {
        return json.writeValueAsString(value);
    }

    private JsonNode read(String value) throws Exception {
        return json.readTree(value);
    }
}
