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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import de.campusshop.cw1.dto.OrderItemResponse;
import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.model.OrderStatus;
import de.campusshop.cw1.service.OrderService;



@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;

    /*
    POST Integration tests
    */

    // valid Json request
    @Test
    void validPostReturns201() throws Exception {

         String VALID_BODY = """
        {               "partnerOrderId": "55555555-5555-4555-8555-555555555555",
                        "buyer": { "id": "33333333-3333-4333-8333-333333333333","fullName": "Alex Customer", "email": "alex@example.com" },
                        "items": [ { "sku": "BOOK-1", "name": "Clean Code", "quantity": 1, "unitPrice": 32.50 } ],
                        "sourceSystem": "partner-a"
        
        }
        """;

        OrderResponse response = new OrderResponse("11111111-1111-4111-8111-111111111111",  
                                 "22222222-2222-4222-8222-222222222222",  
                                "33333333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("73.99"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")),
                                        new OrderItemResponse("USB-CABLE", "USB-C cable", 1, new BigDecimal("8.99"))
                                ));
    

        when(service.importOrder(any())).thenReturn(response);

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY)).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("IMPORTED"));
    }

    // Invalid JSON with invalid value
    @Test
    void invalidPostReturns400() throws Exception {
        String missingValueJson = """
        {
        "partnerOrderId": "22222222-2222-4222-8222-222222222203",
                            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
                            "items": []
        }
        """;

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(missingValueJson)).andExpect(status().isBadRequest());
    }

    // Missing fields
    @Test
    void missingFields() throws Exception{
    String missingFieldsJson = """
    {
        "partnerOrderId":
            "22222222-2222-4222-8222-222222222202",
            "buyer": { "fullName": "Alex Customer",
            "email": "alex@example.com" },
            "items": [ { "sku": "BOOK-1", "quantity": 1,
            "unitPrice": 5.00 } ]
    }
    """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(missingFieldsJson)).andExpect(status().isBadRequest());
}

// Malformed Json
@Test
void malformedJson() throws Exception{
    String malformedJson = """
    {   "partnerOrderId": "x", "items":
        [ { "sku": "BOOK-1", "quantity": 1,
    }
    """;
    
    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(malformedJson)).andExpect(status().isBadRequest());
}

//Empty Json
@Test
void emptyJson() throws Exception{
    String emptyJson = """
    {}
    """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(emptyJson)).andExpect(status().isBadRequest());
}

// Empty request
@Test
void emptyRequest() throws Exception{
    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());
}

// Duplicate request
@Test
void duplicateRequest() throws Exception{
    String duplicateJson = """
    {
     "partnerOrderId": "55555555-5555-4555-8555-555555555555",
                        "buyer": { "id": "33333333-3333-4333-8333-333333333333","fullName": "Alex Customer", "email": "alex@example.com" },
                        "items": [ { "sku": "BOOK-1", "name": "Clean Code", "quantity": 1, "unitPrice": 32.50 } ],
                        "sourceSystem": "partner-a"
    }
    """;

    when(service.importOrder(any            ())).thenThrow(new DuplicateOrderException("55555555-5555-4555-8555-555555555555"));

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(duplicateJson)).andExpect(status().isConflict());

}

/*
GET/orders integration tests
*/

// Valid Request with multiple orders
@Test
void multipleOrders() throws Exception  {
    OrderResponse orderOne = new OrderResponse("11111111-1111-4111-8111-111111111111",  
                                 "22222222-2222-4222-8222-222222222222",  
                                "33333333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("73.99"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")),
                                        new OrderItemResponse("USB-CABLE", "USB-C cable", 1, new BigDecimal("8.99"))
                                ));

    OrderResponse orderTwo = new OrderResponse("22111111-1111-4111-8111-111111111111",  
                                 "11222222-2222-4222-8222-222222222222",  
                                "55533333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("74.00"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-4", "Clean", 4, new BigDecimal("34.00")),
                                        new OrderItemResponse("USB", "USB", 10, new BigDecimal("10.00"))
                                ));

    when(service.findAll()).thenReturn(List.of(orderOne, orderTwo));

    mockMvc.perform(get("/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$.[0].orderId").value("11111111-1111-4111-8111-111111111111"))
            .andExpect(jsonPath("$.[1].orderId").value("22111111-1111-4111-8111-111111111111"));
    
}

//Valid Request but no orders
@Test
void noOrders() throws Exception{
    when(service.findAll()).thenReturn(List.of());

    mockMvc.perform(get("/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
}

/*
GET/orders/{id} integration testing
*/

// valid order id with orders
@Test
void validIdWithOrders() throws Exception{
    OrderResponse order = new OrderResponse("11111111-1111-4111-8111-111111111111",  
                                 "22222222-2222-4222-8222-222222222222",  
                                "33333333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("73.99"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")),
                                        new OrderItemResponse("USB-CABLE", "USB-C cable", 1, new BigDecimal("8.99"))
                                ));

    when(service.findById("11111111-1111-4111-8111-111111111111")).thenReturn(order);

    mockMvc.perform(get("/orders/11111111-1111-4111-8111-111111111111"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.orderId").value("11111111-1111-4111-8111-111111111111"));  
}

// valid order id but no orders
@Test
void validIdWithNoOrders() throws Exception{
    when(service.findById("11111111-1111-4111-8111-111111111100")).thenThrow(new OrderNotFoundException("11111111-1111-4111-8111-111111111100"));

    mockMvc.perform(get("/orders/11111111-1111-4111-8111-111111111100"))
            .andExpect(status().isNotFound());
}

// Invalid request with no order id provided
@Test
void noOrderIdProvided() throws Exception{
    mockMvc.perform(get("/orders/")).andExpect(status().isNotFound());
}

/*
Get/customers/{customerId} Integration Tests
*/

//Valid customer ID with orders
@Test
void validCustomerIdWithMultipleOrders() throws Exception{
    OrderResponse orderOne = new OrderResponse("11111111-1111-4111-8111-111111111111",  
                                 "22222222-2222-4222-8222-222222222222",  
                                "55533333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("73.99"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")),
                                        new OrderItemResponse("USB-CABLE", "USB-C cable", 1, new BigDecimal("8.99"))
                                ));

    OrderResponse orderTwo = new OrderResponse("22111111-1111-4111-8111-111111111111",  
                                 "11222222-2222-4222-8222-222222222222",  
                                "55533333-3333-4333-8333-333333333333", 
                                OrderStatus.IMPORTED, 
                                new BigDecimal("74.00"), 
                                Instant.now(), 
                                List.of(new OrderItemResponse("BOOK-4", "Clean", 4, new BigDecimal("34.00")),
                                        new OrderItemResponse("USB", "USB", 10, new BigDecimal("10.00"))
                                ));

    when(service.findByCustomerId("55533333-3333-4333-8333-333333333333")).thenReturn(List.of(orderOne, orderTwo));

    mockMvc.perform(get("/orders/customer/55533333-3333-4333-8333-333333333333"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$.[0].customerId").value("55533333-3333-4333-8333-333333333333"))
            .andExpect(jsonPath("$.[1].customerId").value("55533333-3333-4333-8333-333333333333"));
}

// Valid Customer Id but no orders
@Test
void validCustomerIdWithNoOrders() throws Exception{
    when(service.findByCustomerId("55533333-3333-4333-8333-333333333333")).thenReturn(List.of());

    mockMvc.perform(get("/orders/customer/55533333-3333-4333-8333-333333333333"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

}

// Invalid request with no customer id provided
@Test
void noCustomerIdProvided() throws Exception{
    mockMvc.perform(get("/orders/customer/")).andExpect(status().isNotFound());
}

/*
delete integration testing
*/

// valid id and delete sucessful
@Test
void sucessfullDelet() throws Exception{
    mockMvc.perform(delete("/orders/22111111-1111-4111-8111-111111111111")).andExpect(status().isNoContent());

    verify(service).deleteById("22111111-1111-4111-8111-111111111111");
}

// valid id but delete no sucessfull
@Test
void unsucessfulDelete() throws Exception{
    doThrow(new OrderNotFoundException("22111111-1111-4111-8111-111111111111"))
            .when(service).deleteById("22111111-1111-4111-8111-111111111111");
    
    mockMvc.perform(delete("/orders/22111111-1111-4111-8111-111111111111")).andExpect(status().isNotFound());        
}

//Invalid delete request
@Test   
void invalidRequest() throws Exception{
    mockMvc.perform(delete("/orders/")).andExpect(status().isNotFound());
}

}
