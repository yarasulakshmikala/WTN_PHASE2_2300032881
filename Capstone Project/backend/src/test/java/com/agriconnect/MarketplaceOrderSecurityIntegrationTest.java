package com.agriconnect;

import com.agriconnect.dto.auth.LoginRequest;
import com.agriconnect.dto.order.CheckoutRequest;
import com.agriconnect.dto.product.ProductRequest;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.*;
import com.agriconnect.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MarketplaceOrderSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private FarmerProfileRepository farmerRepository;
    @Autowired private BuyerProfileRepository buyerRepository;
    @Autowired private AddressRepository addressRepository;
    @Autowired private ProductCategoryRepository categoryRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String farmer1Token;
    private String farmer2Token;
    private String buyer1Token;
    private String buyer2Token;

    private ProductCategory veggies;
    private Product tomato;
    private Product wheat;
    private Address buyer1Address;

    @BeforeEach
    void setup() throws Exception {
        veggies = new ProductCategory();
        veggies.setName("Vegetables");
        veggies.setSlug("vegetables");
        veggies = categoryRepository.save(veggies);

        User admin = createUser("Admin User", "adm@test.com", "9000000000", Role.ADMIN);
        User f1u = createUser("Farmer One", "f1@test.com", "9000000001", Role.FARMER);
        User f2u = createUser("Farmer Two", "f2@test.com", "9000000002", Role.FARMER);
        User b1u = createUser("Buyer One", "b1@test.com", "9000000003", Role.BUYER);
        User b2u = createUser("Buyer Two", "b2@test.com", "9000000004", Role.BUYER);

        FarmerProfile fp1 = createFarmer(f1u, "Farm One", "Maharashtra", "Nashik");
        FarmerProfile fp2 = createFarmer(f2u, "Farm Two", "Punjab", "Ludhiana");
        createBuyer(b1u);
        createBuyer(b2u);

        buyer1Address = new Address();
        buyer1Address.setUser(b1u);
        buyer1Address.setLabel("Home");
        buyer1Address.setRecipientName("Buyer One");
        buyer1Address.setPhone("9000000003");
        buyer1Address.setAddressLine1("10 Main Street");
        buyer1Address.setVillageOrCity("Pune");
        buyer1Address.setDistrict("Pune");
        buyer1Address.setState("Maharashtra");
        buyer1Address.setPincode("411001");
        buyer1Address.setDefault(true);
        buyer1Address = addressRepository.save(buyer1Address);

        tomato = createProduct(fp1, "Fresh Tomato", "50", "40.00", "2");
        wheat = createProduct(fp2, "Whole Wheat", "100", "30.00", "5");

        adminToken = login("adm@test.com");
        farmer1Token = login("f1@test.com");
        farmer2Token = login("f2@test.com");
        buyer1Token = login("b1@test.com");
        buyer2Token = login("b2@test.com");
    }

    @Test
    void farmerCannotEditOrDeleteAnotherFarmersProduct() throws Exception {
        ProductRequest updateReq = new ProductRequest();
        updateReq.setName("Tampered Tomato");
        updateReq.setCategoryId(veggies.getId());
        updateReq.setDescription("Unauthorized edit attempt");
        updateReq.setQuantityAvailable(new BigDecimal("10"));
        updateReq.setUnit(UnitType.KG);
        updateReq.setPricePerUnit(new BigDecimal("1.00"));
        updateReq.setMinOrderQuantity(BigDecimal.ONE);
        updateReq.setQualityGrade(QualityGrade.A);
        updateReq.setFarmingMethod(FarmingMethod.ORGANIC);
        updateReq.setState("Punjab");
        updateReq.setDistrict("Ludhiana");

        mockMvc.perform(put("/api/v1/products/" + tomato.getId())
                        .header("Authorization", "Bearer " + farmer2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/products/" + tomato.getId())
                        .header("Authorization", "Bearer " + farmer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    void cannotPurchaseBeyondStockOrBelowMoq() throws Exception {
        // Below MOQ (tomato MOQ = 2)
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + tomato.getId() + ",\"quantity\":1}"))
                .andExpect(status().isBadRequest());

        // Above available stock (tomato stock = 50)
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + tomato.getId() + ",\"quantity\":80}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void multiFarmerCheckoutSplitsSubordersProtectsPrivacyAndRestoresStockOnCancel() throws Exception {
        // Add 10kg tomato (₹400) from Farmer 1 & 10kg wheat (₹300) from Farmer 2
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + tomato.getId() + ",\"quantity\":10}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + wheat.getId() + ",\"quantity\":10}"))
                .andExpect(status().isOk());

        CheckoutRequest checkout = new CheckoutRequest();
        checkout.setAddressId(buyer1Address.getId());
        checkout.setPaymentMethod(PaymentMethod.ONLINE_SIMULATED);

        MvcResult orderRes = mockMvc.perform(post("/api/v1/orders/checkout")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(checkout)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.sellerOrders.length()").value(2))
                .andExpect(jsonPath("$.data.subtotalAmount").value(700.00))
                .andExpect(jsonPath("$.data.deliveryCharge").value(80.00))
                .andExpect(jsonPath("$.data.totalAmount").value(780.00))
                .andReturn();

        JsonNode orderNode = objectMapper.readTree(orderRes.getResponse().getContentAsString()).path("data");
        long orderId = orderNode.path("id").asLong();

        // Stock decremented accurately
        assertEquals(0, new BigDecimal("40.000").compareTo(productRepository.findById(tomato.getId()).orElseThrow().getQuantityAvailable()));
        assertEquals(0, new BigDecimal("90.000").compareTo(productRepository.findById(wheat.getId()).orElseThrow().getQuantityAvailable()));

        // Buyer 2 CANNOT view or cancel Buyer 1's private order
        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + buyer2Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + buyer2Token))
                .andExpect(status().isForbidden());

        // Simulated payment verification succeeds and updates order paymentStatus + overallStatus
        MvcResult payListRes = mockMvc.perform(get("/api/v1/payments/orders/" + orderId)
                        .header("Authorization", "Bearer " + buyer1Token))
                .andExpect(status().isOk())
                .andReturn();
        long paymentId = objectMapper.readTree(payListRes.getResponse().getContentAsString())
                .path("data").get(0).path("id").asLong();

        mockMvc.perform(post("/api/v1/payments/" + paymentId + "/verify")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"simulateSuccess\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"))
                .andExpect(jsonPath("$.data.simulated").value(true));

        // Cancelling eligible order restores stock & sets payment to REFUND_PENDING
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Changed mind\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.overallStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("REFUND_PENDING"));

        assertEquals(0, new BigDecimal("50.000").compareTo(productRepository.findById(tomato.getId()).orElseThrow().getQuantityAvailable()));
        assertEquals(0, new BigDecimal("100.000").compareTo(productRepository.findById(wheat.getId()).orElseThrow().getQuantityAvailable()));
    }

    @Test
    void buyerCannotAccessAdminDashboardButAdminCan() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + buyer1Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalFarmers").value(2))
                .andExpect(jsonPath("$.data.totalBuyers").value(2))
                .andExpect(jsonPath("$.data.totalProducts").value(2));
    }

    @Test
    void unverifiedPurchaseReviewIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + buyer1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + tomato.getId() + ",\"rating\":5,\"comment\":\"Great tomatoes!\"}"))
                .andExpect(status().isBadRequest());
    }

    private User createUser(String name, String email, String phone, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode("Password@123"));
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    private FarmerProfile createFarmer(User user, String farmName, String state, String district) {
        FarmerProfile fp = new FarmerProfile();
        fp.setUser(user);
        fp.setFarmName(farmName);
        fp.setState(state);
        fp.setDistrict(district);
        fp.setVillage("Village A");
        fp.setContactPhone(user.getPhone());
        fp.setVerificationStatus(VerificationStatus.VERIFIED);
        return farmerRepository.save(fp);
    }

    private void createBuyer(User user) {
        BuyerProfile bp = new BuyerProfile();
        bp.setUser(user);
        bp.setBuyerType(BuyerType.CONSUMER);
        buyerRepository.save(bp);
    }

    private Product createProduct(FarmerProfile farmer, String name, String qty, String price, String moq) {
        Product p = new Product();
        p.setFarmer(farmer);
        p.setCategory(veggies);
        p.setName(name);
        p.setSlug(name.toLowerCase().replace(" ", "-") + "-" + farmer.getId());
        p.setDescription("Fresh farm produce");
        p.setQuantityAvailable(new BigDecimal(qty));
        p.setUnit(UnitType.KG);
        p.setPricePerUnit(new BigDecimal(price));
        p.setMinOrderQuantity(new BigDecimal(moq));
        p.setQualityGrade(QualityGrade.A);
        p.setFarmingMethod(FarmingMethod.ORGANIC);
        p.setState(farmer.getState());
        p.setDistrict(farmer.getDistrict());
        p.setAvailable(true);
        p.setModerationStatus(ModerationStatus.ACTIVE);
        return productRepository.save(p);
    }

    private String login(String email) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword("Password@123");
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("token").asText();
    }
}
