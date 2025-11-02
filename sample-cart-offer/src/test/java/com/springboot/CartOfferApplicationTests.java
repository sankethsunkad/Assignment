package com.springboot;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.controller.ApplyOfferRequest;
import com.springboot.controller.ApplyOfferResponse;
import com.springboot.controller.OfferRequest;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING) // This ensures tests run in alphabetical order
public class CartOfferApplicationTests {

    private static final String BASE_URL = "http://localhost:9001";
    private final ObjectMapper mapper = new ObjectMapper();

    // TC01: Basic FLAT amount offer - run first
    @Test
    public void test01_FlatAmountOfferForValidSegment() throws Exception {
        System.out.println("=== TC01: FLAT Amount Offer for p1 ===");

        List<String> segments = Arrays.asList("p1");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(1);
        offerRequest.setOffer_type("FLATX");
        offerRequest.setOffer_value(10);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(1);
        applyRequest.setRestaurant_id(1);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be reduced by 10", 190, response.getCart_value());
        System.out.println("✓ TC01 Passed: FLAT ₹10 off applied correctly\n");
    }

    // TC02: FLAT percentage offer - run second
    @Test
    public void test02_FlatPercentageOfferForValidSegment() throws Exception {
        System.out.println("=== TC02: FLAT Percentage Offer for p1 ===");

        List<String> segments = Arrays.asList("p2");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(2); // Different restaurant to avoid conflicts
        offerRequest.setOffer_type("FLATX%");
        offerRequest.setOffer_value(10);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(2);
        applyRequest.setRestaurant_id(2);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be reduced by 10%", 180, response.getCart_value());
        System.out.println("✓ TC02 Passed: FLAT 10% off applied correctly\n");
    }

    // TC03: FLAT amount for segment p2 - run third
    @Test
    public void test03_OfferForSegmentP2() throws Exception {
        System.out.println("=== TC03: Offer for Segment p2 ===");

        List<String> segments = Arrays.asList("p2");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(3); // Different restaurant
        offerRequest.setOffer_type("FLATX");
        offerRequest.setOffer_value(50);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(300);
        applyRequest.setUser_id(2);
        applyRequest.setRestaurant_id(3);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be reduced by 50 for p2 user", 250, response.getCart_value());
        System.out.println("✓ TC03 Passed: FLAT ₹50 off for p2 applied correctly\n");
    }

    // TC04: FLAT percentage for segment p3 - run fourth
    @Test
    public void test04_OfferForSegmentP3() throws Exception {
        System.out.println("=== TC04: Offer for Segment p3 ===");

        List<String> segments = Arrays.asList("p3");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(4); // Different restaurant
        offerRequest.setOffer_type("FLATX%");
        offerRequest.setOffer_value(25);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(400);
        applyRequest.setUser_id(3);
        applyRequest.setRestaurant_id(4);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be reduced by 25%", 300, response.getCart_value());
        System.out.println("✓ TC04 Passed: FLAT 25% off for p3 applied correctly\n");
    }

    // TC05: Multiple segments scenario - run fifth
    @Test
    public void test05_MultipleSegmentsUserBelongsToOne() throws Exception {
        System.out.println("=== TC05: Multiple Segments, User in p2 ===");

        // Add offers for multiple segments in restaurant 5
        List<String> segmentsP1 = Arrays.asList("p1");
        OfferRequest offerP1 = new OfferRequest();
        offerP1.setRestaurant_id(5);
        offerP1.setOffer_type("FLATX");
        offerP1.setOffer_value(10);
        offerP1.setCustomer_segment(segmentsP1);
        addOffer(offerP1);

        List<String> segmentsP2 = Arrays.asList("p2");
        OfferRequest offerP2 = new OfferRequest();
        offerP2.setRestaurant_id(5);
        offerP2.setOffer_type("FLATX%");
        offerP2.setOffer_value(10);
        offerP2.setCustomer_segment(segmentsP2);
        addOffer(offerP2);

        // Apply offer to cart - user belongs to p2
        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(100);
        applyRequest.setUser_id(2);
        applyRequest.setRestaurant_id(5);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be reduced by 10% for p2 user", 90, response.getCart_value());
        System.out.println("✓ TC05 Passed: Correct offer applied for user segment p2\n");
    }

    // TC06: No offer scenario - run sixth
    @Test
    public void test06_NoOfferForUserSegment() throws Exception {
        System.out.println("=== TC06: No Offer for User Segment ===");

        // Add offer only for p1 in restaurant 6
        List<String> segments = Arrays.asList("p1");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(6);
        offerRequest.setOffer_type("FLATX");
        offerRequest.setOffer_value(10);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        // Apply offer to cart for p2 user (no offer)
        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(2);
        applyRequest.setRestaurant_id(6);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should remain unchanged when no offer", 200, response.getCart_value());
        System.out.println("✓ TC06 Passed: No discount applied when no matching offer\n");
    }

    // TC07: Different restaurant scenario - run seventh
    @Test
    public void test07_OfferForDifferentRestaurant() throws Exception {
        System.out.println("=== TC07: Offer for Different Restaurant ===");

        // Add offer for restaurant 7
        List<String> segments = Arrays.asList("p1");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(7);
        offerRequest.setOffer_type("FLATX");
        offerRequest.setOffer_value(10);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        // Apply offer to cart for restaurant 8 (different restaurant)
        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(1);
        applyRequest.setRestaurant_id(8);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should remain unchanged for different restaurant", 200, response.getCart_value());
        System.out.println("✓ TC07 Passed: No discount applied for different restaurant\n");
    }

    // TC08: Zero discount scenario - run eighth
    @Test
    public void test08_FlatXWithZeroValue() throws Exception {
        System.out.println("=== TC08: FLATX with 0 Value ===");

        List<String> segments = Arrays.asList("p1");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(9);
        offerRequest.setOffer_type("FLATX");
        offerRequest.setOffer_value(0);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(1);
        applyRequest.setRestaurant_id(9);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should remain unchanged with 0 discount", 200, response.getCart_value());
        System.out.println("✓ TC08 Passed: Zero discount applied correctly\n");
    }

    // TC09: 100% discount scenario - run ninth
    @Test
    public void test09_FlatPercentageWith100PercentOff() throws Exception {
        System.out.println("=== TC09: FLATX% with 100% Off ===");

        List<String> segments = Arrays.asList("p1");
        OfferRequest offerRequest = new OfferRequest();
        offerRequest.setRestaurant_id(10);
        offerRequest.setOffer_type("FLATX%");
        offerRequest.setOffer_value(100);
        offerRequest.setCustomer_segment(segments);

        boolean offerAdded = addOffer(offerRequest);
        assertTrue("Offer should be added successfully", offerAdded);

        ApplyOfferRequest applyRequest = new ApplyOfferRequest();
        applyRequest.setCart_value(200);
        applyRequest.setUser_id(1);
        applyRequest.setRestaurant_id(10);

        ApplyOfferResponse response = applyOffer(applyRequest);

        assertEquals("Cart value should be 0 with 100% discount", 0, response.getCart_value());
        System.out.println("✓ TC09 Passed: 100% discount applied correctly\n");
    }

    // Helper methods
    private boolean addOffer(OfferRequest offerRequest) throws Exception {
        String urlString = BASE_URL + "/api/v1/offer";
        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        String jsonPayload = mapper.writeValueAsString(offerRequest);

        try (OutputStream os = con.getOutputStream()) {
            os.write(jsonPayload.getBytes());
        }

        int responseCode = con.getResponseCode();
        System.out.println("Add Offer Response Code: " + responseCode);

        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                System.out.println("Offer added successfully: " + response);
            }
            return true;
        } else {
            System.out.println("Failed to add offer, response code: " + responseCode);
            return false;
        }
    }

    private ApplyOfferResponse applyOffer(ApplyOfferRequest applyOfferRequest) throws Exception {
        String urlString = BASE_URL + "/api/v1/cart/apply_offer";
        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        String jsonPayload = mapper.writeValueAsString(applyOfferRequest);

        try (OutputStream os = con.getOutputStream()) {
            os.write(jsonPayload.getBytes());
        }

        int responseCode = con.getResponseCode();
        System.out.println("Apply Offer Response Code: " + responseCode);

        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                System.out.println("Apply Offer Response: " + response);
                return mapper.readValue(response.toString(), ApplyOfferResponse.class);
            }
        } else {
            System.out.println("Apply offer failed with code: " + responseCode);
            throw new RuntimeException("Apply offer failed with HTTP code: " + responseCode);
        }
    }
}