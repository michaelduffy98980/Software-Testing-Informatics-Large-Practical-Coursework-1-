package de.campusshop.cw1.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.http.MediaType;
import static org.mockito.ArgumentMatchers.any;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.service.OrderService;
import java.io.IOException;
import de.campusshop.cw1.exception.StorageException;

@WebMvcTest(OrderController.class)
public class GlobalExceptionHanderTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;


    //Order not found 404
    @Test
    void orderNotFound() throws Exception {
        when(service.findById("12111111-1111-1111-1111-111111111111")).thenThrow(new OrderNotFoundException("12111111-1111-1111-1111-111111111111"));

        mockMvc.perform(get("/orders/12111111-1111-1111-1111-111111111111"))
                        .andExpect(status().isNotFound())
                        .andExpect(jsonPath("$.code").exists())
                        .andExpect(jsonPath("$.message").value("Order not found: 12111111-1111-1111-1111-111111111111"))
                        .andExpect(jsonPath("$.timestamp").exists());

    }

    //Validation failed 400
    @Test
    void validationFail() throws Exception{
        String invalidJson = """
        { "partnerOrderId": "",
        "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
        "items": [ { "sku": "BOOK-1", "quantity": 1,"unitPrice": 5.00 } ]
        }
        """;

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // Malformed JSON 400
    @Test
    void malformedJson() throws Exception{
        String malformedJson = """
        {{ "partnerOrderId": "x", "items": [ { "sku": "BOOK-1", "quantity": 1,
        }
        """;

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    //Duplicate Order 409
    @Test
    void duplicateOrder() throws Exception{

        String duplicateJson = """
        {
            "partnerOrderId":
                "22222222-2222-4222-8222-222222222222",
                "buyer": {
                        "id": "33333333-3333-4333-8333-333333333333",
                        "fullName": "Alex Customer",
                        "email": "alex@example.com" },
                        "items": [
                                { "sku": "BOOK-1", "name": "Clean Code",
                                    "quantity": 2, "unitPrice": 32.50 } ],
                                    "sourceSystem": "partner-a" 
        }
        """;

        when(service.importOrder(any())).thenThrow(new DuplicateOrderException("22222222-2222-4222-8222-222222222222"));

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(duplicateJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // Storage Failure
    @Test
    void storageFailure() throws Exception{
        when(service.importOrder(any())).thenThrow(new StorageException("Order save failed", new IOException("Disk is full")));

        String validJson = """
        {
            "partnerOrderId":
                "22222222-2222-4222-8222-222222222222",
                "buyer": {
                        "id": "33333333-3333-4333-8333-333333333333",
                        "fullName": "Alex Customer",
                        "email": "alex@example.com" },
                        "items": [
                                { "sku": "BOOK-1", "name": "Clean Code",
                                    "quantity": 2, "unitPrice": 32.50 } ],
                                    "sourceSystem": "partner-a" 
        }
        """;

        mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(validJson))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("FAILURE"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // Unknown error
    @Test
    void unknownError() throws Exception{
        when(service.findAll()).thenThrow(new RuntimeException("Unexpected errr"));


        mockMvc.perform(get("/orders"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("FAILURE"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    //Additional no endpoint 404 test
    @Test
    void noEndPoint() throws Exception{
        mockMvc.perform(get("/orders/"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }



}
