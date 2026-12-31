package com.agriconnect.config;

import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.*;
import com.agriconnect.repository.*;
import com.agriconnect.util.SlugUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final BuyerProfileRepository buyerProfileRepository;
    private final AddressRepository addressRepository;
    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final MarketPriceRepository marketPriceRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(UserRepository userRepository,
                         FarmerProfileRepository farmerProfileRepository,
                         BuyerProfileRepository buyerProfileRepository,
                         AddressRepository addressRepository,
                         ProductCategoryRepository categoryRepository,
                         ProductRepository productRepository,
                         CartRepository cartRepository,
                         WishlistRepository wishlistRepository,
                         MarketPriceRepository marketPriceRepository,
                         NotificationRepository notificationRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.buyerProfileRepository = buyerProfileRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.wishlistRepository = wishlistRepository;
        this.marketPriceRepository = marketPriceRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCategories();
        User admin = seedAdmin();
        if (farmerProfileRepository.count() == 0) {
            FarmerProfile f1 = seedFarmer(
                    "Ramesh Kulkarni", "farmer1@agriconnect.com", "9876500001",
                    "Green Valley Organic Farm", "Nashik", "Maharashtra", "Pimpalgaon",
                    "Family-owned organic farm specializing in fresh vegetables, heirloom tomatoes, and Alphonso mangoes.",
                    VerificationStatus.VERIFIED, admin
            );
            FarmerProfile f2 = seedFarmer(
                    "Harpreet Singh", "farmer2@agriconnect.com", "9876500002",
                    "Golden Harvest Farms", "Ludhiana", "Punjab", "Khanna",
                    "Multi-generation grain and pulse farm supplying direct-from-harvest wheat, basmati rice, and mustard.",
                    VerificationStatus.VERIFIED, admin
            );
            seedProducts(f1, f2);
        }
        if (buyerProfileRepository.count() == 0) {
            seedBuyer("Ananya Sharma", "buyer@agriconnect.com", "9876500010",
                    BuyerType.CONSUMER, null, "Pune", "Maharashtra");
            seedBuyer("Vikram Patel", "retailer@agriconnect.com", "9876500011",
                    BuyerType.RETAILER, "FreshMart Grocers", "Ahmedabad", "Gujarat");
        }
        if (marketPriceRepository.count() == 0) {
            seedMarketPrices();
        }
        log.info("AgriConnect dev seed check complete. Demo password: Password@123");
    }

    private void seedCategories() {
        List<String[]> cats = List.of(
                new String[]{"Vegetables", "vegetables", "Fresh farm-picked seasonal vegetables.", "Carrot"},
                new String[]{"Fruits", "fruits", "Naturally ripened orchard fruits.", "Apple"},
                new String[]{"Grains", "grains", "Whole wheat, rice, millets, and maize.", "Wheat"},
                new String[]{"Pulses", "pulses", "Protein-rich lentils, chickpeas, and dals.", "Bean"},
                new String[]{"Oilseeds", "oilseeds", "Groundnut, mustard, soybean, and sesame.", "Droplet"},
                new String[]{"Spices", "spices", "Aromatic whole and dried spices.", "Flame"},
                new String[]{"Other Agricultural Produce", "other-produce", "Honey, jaggery, coconut, and allied produce.", "Sprout"}
        );
        int order = 1;
        for (String[] c : cats) {
            if (!categoryRepository.existsBySlug(c[1])) {
                ProductCategory pc = new ProductCategory();
                pc.setName(c[0]);
                pc.setSlug(c[1]);
                pc.setDescription(c[2]);
                pc.setIconName(c[3]);
                pc.setActive(true);
                pc.setDisplayOrder(order);
                categoryRepository.save(pc);
            }
            order++;
        }
    }

    private User seedAdmin() {
        return userRepository.findByEmailIgnoreCase("admin@agriconnect.com").orElseGet(() -> {
            User u = new User();
            u.setFullName("Platform Administrator");
            u.setEmail("admin@agriconnect.com");
            u.setPhone("9876500000");
            u.setPasswordHash(passwordEncoder.encode("Password@123"));
            u.setRole(Role.ADMIN);
            u.setActive(true);
            u.setEmailVerified(true);
            return userRepository.save(u);
        });
    }

    private FarmerProfile seedFarmer(String name, String email, String phone, String farmName,
                                     String district, String state, String village, String desc,
                                     VerificationStatus status, User admin) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode("Password@123"));
        u.setRole(Role.FARMER);
        u.setActive(true);
        u.setEmailVerified(true);
        u = userRepository.save(u);

        FarmerProfile fp = new FarmerProfile();
        fp.setUser(u);
        fp.setFarmName(farmName);
        fp.setDescription(desc);
        fp.setDistrict(district);
        fp.setState(state);
        fp.setVillage(village);
        fp.setPincode("422209");
        fp.setContactPhone(phone);
        fp.setContactEmail(email);
        fp.setVerificationStatus(status);
        fp.setVerifiedBy(admin);
        fp.setVerifiedAt(Instant.now());
        fp = farmerProfileRepository.save(fp);

        Notification n = new Notification();
        n.setUser(u);
        n.setType(NotificationType.FARMER_VERIFICATION);
        n.setTitle("Farm Verified");
        n.setMessage("Your farm '" + farmName + "' is verified and ready to list produce.");
        notificationRepository.save(n);

        return fp;
    }

    private void seedBuyer(String name, String email, String phone, BuyerType type,
                           String businessName, String district, String state) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode("Password@123"));
        u.setRole(Role.BUYER);
        u.setActive(true);
        u.setEmailVerified(true);
        u = userRepository.save(u);

        BuyerProfile bp = new BuyerProfile();
        bp.setUser(u);
        bp.setBuyerType(type);
        bp.setBusinessName(businessName);
        bp.setPreferredLocation(district + ", " + state);
        buyerProfileRepository.save(bp);

        Cart cart = new Cart();
        cart.setBuyer(u);
        cartRepository.save(cart);

        Wishlist wishlist = new Wishlist();
        wishlist.setBuyer(u);
        wishlistRepository.save(wishlist);

        Address addr = new Address();
        addr.setUser(u);
        addr.setLabel("Home");
        addr.setRecipientName(name);
        addr.setPhone(phone);
        addr.setAddressLine1("42 Market Road, Sector 4");
        addr.setVillageOrCity(district);
        addr.setDistrict(district);
        addr.setState(state);
        addr.setPincode("411001");
        addr.setDefault(true);
        addressRepository.save(addr);
    }

    private void seedProducts(FarmerProfile f1, FarmerProfile f2) {
        createSampleProduct(f1, "vegetables", "Organic Vine Tomatoes", "Hybrid Roma",
                "Firm, juicy vine-ripened tomatoes grown without synthetic pesticides. Harvested daily for peak flavor.",
                "250", UnitType.KG, "34.00", "2", QualityGrade.ORGANIC_CERTIFIED, FarmingMethod.ORGANIC,
                LocalDate.now().minusDays(1),
                "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f1, "vegetables", "Nashik Red Onions", "Bhima Kiran",
                "Cured red onions with long shelf life and crisp pungency, ideal for households and wholesalers.",
                "800", UnitType.KG, "28.00", "5", QualityGrade.A, FarmingMethod.NATURAL,
                LocalDate.now().minusDays(4),
                "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f1, "fruits", "Ratnagiri Alphonso Mangoes", "Hapus",
                "Naturally ripened GI-style orchard mangoes packed safely in ventilated crates.",
                "120", UnitType.DOZEN, "650.00", "1", QualityGrade.A_PLUS, FarmingMethod.NATURAL,
                LocalDate.now().minusDays(2),
                "https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f1, "vegetables", "Fresh Green Spinach", "Desi Palak",
                "Tender leafy spinach bunches washed and bundled early morning for maximum freshness.",
                "150", UnitType.BUNCH, "18.00", "2", QualityGrade.A, FarmingMethod.ORGANIC,
                LocalDate.now(),
                "https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f2, "grains", "Sharbati Whole Wheat", "HI-1544",
                "Sun-dried golden wheat grains cleaned and graded directly at the farm gate.",
                "1200", UnitType.KG, "32.00", "10", QualityGrade.A_PLUS, FarmingMethod.CONVENTIONAL,
                LocalDate.now().minusDays(12),
                "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f2, "grains", "Aged Basmati Rice", "Pusa 1121",
                "Extra-long aromatic basmati rice aged for rich aroma and non-sticky fluffy cooking.",
                "600", UnitType.KG, "95.00", "5", QualityGrade.A_PLUS, FarmingMethod.CONVENTIONAL,
                LocalDate.now().minusDays(30),
                "https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f2, "pulses", "Unpolished Chana Dal", "Desi Chickpea",
                "High-protein split chickpeas with natural color and zero artificial polish.",
                "450", UnitType.KG, "78.00", "2", QualityGrade.A, FarmingMethod.NATURAL,
                LocalDate.now().minusDays(15),
                "https://images.unsplash.com/photo-1515543904379-3d757afe72e4?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f2, "oilseeds", "Yellow Mustard Seeds", "Pusa Bold",
                "Oil-rich clean mustard seeds suitable for cold-pressed oil extraction and culinary use.",
                "380", UnitType.KG, "72.00", "5", QualityGrade.A, FarmingMethod.CONVENTIONAL,
                LocalDate.now().minusDays(20),
                "https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f1, "spices", "Salem Dried Turmeric Fingers", "Erode Local",
                "High-curcumin sun-dried whole turmeric fingers with deep amber aroma.",
                "200", UnitType.KG, "165.00", "1", QualityGrade.ORGANIC_CERTIFIED, FarmingMethod.ORGANIC,
                LocalDate.now().minusDays(25),
                "https://images.unsplash.com/photo-1615485500704-8e990f9900f7?auto=format&fit=crop&w=900&q=80");

        createSampleProduct(f1, "other-produce", "Raw Forest Honey", "Multiflora",
                "Unheated, unfiltered raw honey harvested sustainably from apiaries bordering orchard groves.",
                "90", UnitType.LITER, "520.00", "1", QualityGrade.ORGANIC_CERTIFIED, FarmingMethod.NATURAL,
                LocalDate.now().minusDays(10),
                "https://images.unsplash.com/photo-1587049352846-4a222e784d38?auto=format&fit=crop&w=900&q=80");
    }

    private void createSampleProduct(FarmerProfile farmer, String categorySlug, String name, String variety,
                                     String description, String qty, UnitType unit, String price, String moq,
                                     QualityGrade grade, FarmingMethod method, LocalDate harvestDate, String imageUrl) {
        ProductCategory cat = categoryRepository.findBySlug(categorySlug).orElseThrow();
        Product p = new Product();
        p.setFarmer(farmer);
        p.setCategory(cat);
        p.setName(name);
        p.setSlug(SlugUtils.toUniqueSlug(name));
        p.setDescription(description);
        p.setCropVariety(variety);
        p.setQuantityAvailable(new BigDecimal(qty));
        p.setUnit(unit);
        p.setPricePerUnit(new BigDecimal(price));
        p.setMinOrderQuantity(new BigDecimal(moq));
        p.setQualityGrade(grade);
        p.setFarmingMethod(method);
        p.setHarvestDate(harvestDate);
        p.setState(farmer.getState());
        p.setDistrict(farmer.getDistrict());
        p.setVillage(farmer.getVillage());
        p.setAvailable(true);
        p.setModerationStatus(ModerationStatus.ACTIVE);

        ProductImage img = new ProductImage();
        img.setProduct(p);
        img.setImageUrl(imageUrl);
        img.setAltText(name);
        img.setPrimaryImage(true);
        img.setDisplayOrder(0);
        p.getImages().add(img);

        productRepository.save(p);
    }

    private void seedMarketPrices() {
        LocalDate today = LocalDate.now();
        savePrice("Tomato", "vegetables", "Lasalgaon Mandi (Sample)", "Nashik", "Maharashtra", "1400", "2200", "1850", today.minusDays(6));
        savePrice("Tomato", "vegetables", "Lasalgaon Mandi (Sample)", "Nashik", "Maharashtra", "1500", "2350", "1920", today.minusDays(3));
        savePrice("Tomato", "vegetables", "Lasalgaon Mandi (Sample)", "Nashik", "Maharashtra", "1600", "2500", "2050", today);
        savePrice("Onion", "vegetables", "Pimpalgaon Mandi (Sample)", "Nashik", "Maharashtra", "1800", "2700", "2250", today.minusDays(6));
        savePrice("Onion", "vegetables", "Pimpalgaon Mandi (Sample)", "Nashik", "Maharashtra", "1900", "2850", "2400", today);
        savePrice("Wheat", "grains", "Khanna Mandi (Sample)", "Ludhiana", "Punjab", "2275", "2550", "2420", today.minusDays(6));
        savePrice("Wheat", "grains", "Khanna Mandi (Sample)", "Ludhiana", "Punjab", "2300", "2600", "2465", today);
        savePrice("Basmati Rice", "grains", "Karnal Mandi (Sample)", "Karnal", "Haryana", "3600", "4400", "4050", today);
        savePrice("Turmeric", "spices", "Erode Mandi (Sample)", "Erode", "Tamil Nadu", "11200", "14500", "12900", today);
        savePrice("Chana (Chickpea)", "pulses", "Indore Mandi (Sample)", "Indore", "Madhya Pradesh", "5400", "6200", "5820", today);
        savePrice("Groundnut", "oilseeds", "Rajkot Mandi (Sample)", "Rajkot", "Gujarat", "5900", "6900", "6450", today);
        savePrice("Mango (Alphonso)", "fruits", "Ratnagiri Market (Sample)", "Ratnagiri", "Maharashtra", "4500", "6800", "5600", today);
    }

    private void savePrice(String crop, String categorySlug, String market, String district, String state,
                           String min, String max, String avg, LocalDate date) {
        MarketPrice mp = new MarketPrice();
        mp.setCropName(crop);
        mp.setCategory(categoryRepository.findBySlug(categorySlug).orElse(null));
        mp.setMarketName(market);
        mp.setDistrict(district);
        mp.setState(state);
        mp.setMinPrice(new BigDecimal(min));
        mp.setMaxPrice(new BigDecimal(max));
        mp.setAvgPrice(new BigDecimal(avg));
        mp.setUnit("QUINTAL");
        mp.setPriceDate(date);
        mp.setDataSource(MarketDataSource.SAMPLE_DEMO);
        mp.setSampleData(true);
        marketPriceRepository.save(mp);
    }
}
