package com.wipro.talentnext.product;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class ProductControllerTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository repository;

    @BeforeEach
    void clearProducts() {
        repository.deleteAll();
    }

    @Test
    void createsAndReadsProduct() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(product("Keyboard", "Mechanical keyboard", "79.99", 10)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Keyboard"));
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stock").value(10));
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(79.99));
    }

    @Test
    void updatesProduct() throws Exception {
        long id = repository.save(new Product("Mouse", "Wireless mouse",
                new java.math.BigDecimal("25.00"), 5)).getId();
        mockMvc.perform(put("/api/products/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(product("Mouse Pro", "Updated mouse", "35.00", 8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse Pro"))
                .andExpect(jsonPath("$.stock").value(8));
    }

    @Test
    void deletesProduct() throws Exception {
        long id = repository.save(new Product("Mouse", "Wireless mouse",
                new java.math.BigDecimal("25.00"), 5)).getId();
        mockMvc.perform(delete("/api/products/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void reportsMissingProduct() throws Exception {
        mockMvc.perform(get("/api/products/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("999")));
    }

    @Test
    void rejectsInvalidProduct() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(product("", "desc", "0", -1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists())
                .andExpect(jsonPath("$.fieldErrors.stock").exists());
    }

    private String product(String name, String description, String price, int stock) {
        return """
                {"name":"%s","description":"%s","price":%s,"stock":%d}
                """.formatted(name, description, price, stock);
    }
}
