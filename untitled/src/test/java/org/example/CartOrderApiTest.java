package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.example.service.member.MemberService;
import org.example.service.product.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class CartOrderApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired MemberService members;
    @Autowired ProductService products;

    private MockHttpSession login() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        members.register(email, "회원", "password123");
        MockHttpSession session = new MockHttpSession();
        mvc.perform(withToken(session, post("/api/login")).param("email", email).param("password", "password123"))
                .andExpect(status().isNoContent());
        return session;
    }

    private MockHttpServletRequestBuilder withToken(MockHttpSession session, MockHttpServletRequestBuilder request)
            throws Exception {
        String json = mvc.perform(get("/api/csrf").session(session)).andReturn().getResponse().getContentAsString();
        return request.session(session).header("X-CSRF-TOKEN", mapper.readTree(json).get("token").asText());
    }

    private void add(MockHttpSession session, long id) throws Exception {
        mvc.perform(withToken(session, post("/api/cart/items")).contentType("application/json")
                .content("{\"productId\":" + id + ",\"quantity\":1}")).andExpect(status().isNoContent());
    }

    @Test
    void checkoutUsesOnlyCurrentMembersCart() throws Exception {
        mvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
        var first = login();
        var second = login();
        long id = products.create("컵", 3000, 5).id();
        add(first, id);
        add(first, id);
        add(second, id);
        mvc.perform(get("/api/cart").session(first)).andExpect(jsonPath("$.totalPriceWon").value(6000))
                .andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(withToken(first, patch("/api/cart/items/{id}", id)).contentType("application/json")
                .content("{\"quantity\":3}")).andExpect(status().isNoContent());
        assertEquals(5, products.findOne(id).stock());
        String json = mvc.perform(withToken(first, post("/api/orders/from-cart")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.totalPriceWon").value(9000))
                .andReturn().getResponse().getContentAsString();
        long order = mapper.readTree(json).get("id").asLong();
        assertEquals(2, products.findOne(id).stock());
        mvc.perform(get("/api/orders/{id}", order).session(first)).andExpect(jsonPath("$.lines[0].quantity").value(3));
        mvc.perform(get("/api/orders/{id}", order).session(second)).andExpect(status().isNotFound());
        mvc.perform(withToken(first, post("/api/orders/from-cart"))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/cart").session(second)).andExpect(jsonPath("$.items[0].quantity").value(1));
    }

    @Test
    void shortageRollsBackStockAndKeepsCart() throws Exception {
        var session = login();
        long a = products.create("A", 100, 1).id();
        long b = products.create("B", 200, 1).id();
        add(session, a);
        add(session, b);
        mvc.perform(withToken(session, post("/api/orders")).contentType("application/json")
                .content("{\"lines\":[{\"productId\":" + b + ",\"quantity\":1}]}")).andExpect(status().isCreated());
        mvc.perform(withToken(session, post("/api/orders/from-cart"))).andExpect(status().isConflict());
        assertEquals(1, products.findOne(a).stock());
        mvc.perform(get("/api/orders").session(session)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/cart").session(session)).andExpect(jsonPath("$.items.length()").value(2));
        mvc.perform(withToken(session, patch("/api/cart/items/{id}", a)).contentType("application/json")
                .content("{\"quantity\":0}")).andExpect(status().isBadRequest());
        mvc.perform(withToken(session, delete("/api/cart/items/{id}", b))).andExpect(status().isNoContent());
        mvc.perform(get("/api/cart").session(session)).andExpect(jsonPath("$.totalPriceWon").value(100));
        mvc.perform(withToken(session, delete("/api/cart"))).andExpect(status().isNoContent());
        mvc.perform(get("/api/cart").session(session)).andExpect(jsonPath("$.items").isEmpty());
    }
}
