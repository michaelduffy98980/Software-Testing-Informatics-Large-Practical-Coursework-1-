package de.campusshop.cw1.controller;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.campusshop.cw1.dto.OrderItemResponse;
import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.model.OrderStatus;
import de.campusshop.cw1.service.OrderService;


/**
 * Web-layer tests for {@link OrderController} using {@link MockMvc} and a mocked service
 * (Week 6).
 *
 * <p>TODO (student): assert that a valid {@code POST /partner-orders} returns
 * {@code 201} and an invalid one returns {@code 400}.
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;


    private OrderResponse sampleResponse() {
        return new OrderResponse("11111111-1111-4111-8111-111111111111",  
                                 "22222222-2222-4222-8222-222222222222",  
                                "33333333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("73.99"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")),
                                        new OrderItemResponse("USB-CABLE", "USB-C cable", 1, new BigDecimal("8.99"))
                                ));
    }

    private static final String VALID_BODY = """
                    {
                        "partnerOrderId": "55555555-5555-4555-8555-555555555555",
                        "buyer": { "id": "33333333-3333-4333-8333-333333333333","fullName": "Alex Customer", "email": "alex@example.com" },
                        "items": [ { "sku": "BOOK-1", "name": "Clean Code", "quantity": 1, "unitPrice": 32.50 } ],
                        "sourceSystem": "partner-a" 
                    }
                        """;
                    
                    

    @Test
    void validPostReturns201() throws Exception {
        when(service.importOrder(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY)).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("IMPORTED"));
    }


    private static final String INVALID_BODY = """
                        {
                            "partnerOrderId": "22222222-2222-4222-8222-222222222203",
                            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
                            "items": [] }
    """;

    
    @Test
    void invalidPostReturns400() throws Exception {
        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(INVALID_BODY)).andExpect(status().isBadRequest());
    }
}
