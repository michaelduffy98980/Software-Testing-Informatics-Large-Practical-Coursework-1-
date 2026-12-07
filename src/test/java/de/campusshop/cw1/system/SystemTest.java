package de.campusshop.cw1.system;

import java.nio.file.Path;
 
import static org.hamcrest.Matchers.not;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.nio.file.Files;
import static org.assertj.core.api.Assertions.assertThat;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.campusshop.cw1.config.StorageProperties;
import de.campusshop.cw1.repository.FileOrderRepository;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest 
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)

public class SystemTest {

    @TempDir 
    static Path tempdir;

    @DynamicPropertySource 
    static void storage(DynamicPropertyRegistry registry){
        registry.add("app.storage.file", () -> tempdir.resolve("orders.json").toString());
    }

    @Autowired 
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectmapper;

    static String orderId;


/* As per LO2 testing plan, I am using the cw1 spec's autograding tests first to cover the inital system testing
*/

/*
System Testing using Spec
*/

// P1 health check on the system
@Test
@Order(1)
void p1HealthCheck() throws Exception{
    mockMvc.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"));
}

//P2 post creating correct order
@Test 
@Order(2)
void p2PostOrder() throws Exception{
    String json = """
    { "partnerOrderId": "22222222-2222-4222-8222-222222222222",
        "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
        "items": [ {"sku": "BOOK-1", "name": "Clean Code", "quantity": 2, "unitPrice": 32.50 }, {"sku": "USB-CABLE", "name": "USB-C Cable", "quantity": 1, "unitPrice": 8.99 }],
        "sourceSystem": "partner-a"
    }
    """;
    
    String response = mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").exists())
            .andExpect(jsonPath("$.status").value("IMPORTED"))
            .andExpect(jsonPath("$.totalAmount").value(73.99))
            .andExpect(jsonPath("$.items.length()").value(2))
            .andReturn().getResponse().getContentAsString();

    orderId = JsonPath.read(response, "$.orderId");
}

//p3 Getting p2's order
@Test 
@Order(3)
void p3GettingP2() throws Exception{
    mockMvc.perform(get("/orders"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$.[0].orderId").value(orderId));

}

//p4 looking up p2 using orderId
@Test
@Order(4)
void p4GettingP2ByOrderId() throws Exception{
    mockMvc.perform(get("/orders/" + orderId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.orderId").value(orderId))
        .andExpect(jsonPath("$.externalOrderId").value("22222222-2222-4222-8222-222222222222"))
        .andExpect(jsonPath("$.customerId").value("33333333-3333-4333-8333-333333333333"))
        .andExpect(jsonPath("$.status").value("IMPORTED"))
        .andExpect(jsonPath("$.totalAmount").value(73.99))
        .andExpect(jsonPath("$.items.length()").value(2));
}

// p5 looking up p2 usig customer id
@Test 
@Order(5)
void p5LookingUpP2ByCustomerId() throws Exception{
    mockMvc.perform(get("/orders/customer/33333333-3333-4333-8333-333333333333"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$.[0].orderId").value(orderId));
}

//p6 looking up cusomter id which is not exists
@Test 
@Order(6)
void p6LookingForCustomerIdWhichDoesNotExist() throws Exception{
    mockMvc.perform(get("/orders/customer/UNKNOWN"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
}

//P7 adding a new order
@Test 
@Order(7)
void p7AddingNewOrder() throws Exception{
    String jsonTwo = """
    {   "partnerOrderId": "55555555-5555-4555-8555-555555555555",
        "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
        "items": [ { "sku": "BOOK-1", "name": "Clean Code", "quantity": 1, "unitPrice": 32.50 } ],
        "sourceSystem": "partner-a"
    }
    """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(jsonTwo))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").exists())
            .andExpect(jsonPath("$.orderId").value(not(orderId)))
            .andExpect(jsonPath("$.status").value("IMPORTED"))
            .andExpect(jsonPath("$.totalAmount").value(32.50))
            .andExpect(jsonPath("$.items.length()").value(1));
        }

    //P8 deleting P2s order
    @Test
    @Order(8)
    void p8DeletingP2Order() throws Exception{
        mockMvc.perform(delete("/orders/" + orderId))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    //P9 getting P2 after it is deleted
    @Test
    @Order(9)
    void p9GettingP2AdterDeletion() throws Exception{
        mockMvc.perform(get("/orders/" + orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.message").exists());
    }


    // N1 posting a malformed json
    @Test 
    @Order(10)
    void postMalformedJson() throws Exception{
        String json = """
        { "partnerOrderId": "x", "items": [ { "sku": "BOOK-1", "quantity": 1, 
        """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").exists())
        .andExpect(jsonPath("$.code").value("MALFORMED"));


    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));

    }

    // N2 missing buyerid
    @Test 
    @Order(11)
    void jsonMissingValue() throws Exception{
        String json = """
        {   "partnerOrderId": "22222222-2222-4222-8222-222222222202",
            "buyer": { "fullName": "Alex Customer", "email": "alex@example.com" },
            "items": [ { "sku": "BOOK-1", "quantity": 1, "unitPrice": 5.00 } ]
        }
        """;
    
    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));
        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N3 empty items
    @Test 
    @Order(12)
    void jsonMissingItems() throws Exception {
        String json = """
        { "partnerOrderId": "22222222-2222-4222-8222-222222222203",
            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
            "items": []
        }
        """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));

        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N4 Invalid Quantity
    @Test 
    @Order(13)
    void jsonInvalidQuantity() throws Exception{
        String json = """
        { "partnerOrderId": "22222222-2222-4222-8222-222222222204",
            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
            "items": [ { "sku": "BOOK-1", "quantity": 0, "unitPrice": 5.00 } ]
        }
        """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));

        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N5 negative unit price
    @Test 
    @Order(14)
    void jsonNegativeUnitPrice() throws Exception{
        String json = """
        { "partnerOrderId": "22222222-2222-4222-8222-222222222205",
            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
            "items": [ { "sku": "BOOK-1", "quantity": 1, "unitPrice": -5.00 } ]
        }
        """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));

        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N6 Invalid email 
    @Test
    @Order(15)
    void jsonInvalidEmail() throws Exception{
        String json = """
        { "partnerOrderId": "22222222-2222-4222-8222-222222222206",
            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "not-an-email" },
            "items": [ { "sku": "BOOK-1", "quantity": 1, "unitPrice": 5.00 } ]
        }
        """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));

        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N7 blank partnerOrderID
    @Test 
    @Order(16)
    void jsonBlankOrderId() throws Exception{
        String json = """
        { "partnerOrderId": "",
            "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
            "items": [ { "sku": "BOOK-1", "quantity": 1, "unitPrice": 5.00 } ]
        }
        """;
    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").exists())
            .andExpect(jsonPath("$.code").value("INVALID"));

        
    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

    // N8 unknown OrderId
    @Test 
    @Order(17)
    void getUnknownOrderId() throws Exception{
        mockMvc.perform(get("/orders/00000000-0000-4000-8000-000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    // N9 Deleting an unknown orderID
    @Test 
    @Order(18)
    void deletingUnknownOrderId() throws Exception{
        mockMvc.perform(delete("/orders/00000000-0000-4000-8000-000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    // N10 dupplicate order post
    @Test
    @Order(19)
    void postingDuplicateOrder() throws Exception{
        String json = """
    {   "partnerOrderId": "55555555-5555-4555-8555-555555555555",
        "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
        "items": [ { "sku": "BOOK-1", "name": "Clean Code", "quantity": 1, "unitPrice": 32.50 } ],
        "sourceSystem": "partner-a"
    }
    """;

    mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("DUPLICATE"));

    mockMvc.perform(get("/orders")).andExpect(jsonPath("$.length()").value(1));
    }

/*
My Own Additional System tests
*/

// 1. checking that the post is saved into disk
@Test 
@Order(20)
void checkingPostGoesToDisk() throws Exception{
    String json = """
    { "partnerOrderId": "22222222-2222-4222-8222-222222222222",
        "buyer": { "id": "33333333-3333-4333-8333-333333333333", "fullName": "Alex Customer", "email": "alex@example.com" },
        "items": [ {"sku": "BOOK-1", "name": "Clean Code", "quantity": 2, "unitPrice": 32.50 }, {"sku": "USB-CABLE", "name": "USB-C Cable", "quantity": 1, "unitPrice": 8.99 }],
        "sourceSystem": "partner-a"
    }
    """;

    String response = mockMvc.perform(post("/partner-orders").contentType(MediaType.APPLICATION_JSON).content(json))
                            .andExpect(status().isCreated())
                            .andReturn().getResponse().getContentAsString();

                            String newOrderId = JsonPath.read(response, "$.orderId");
                            String file = Files.readString(tempdir.resolve("orders.json"));

                            assertThat(file.trim()).startsWith("[");
                            assertThat(file).contains(newOrderId);
}

//2. checking that a restart loads the correct contents from disk : disk will contain p7 and p2 
@Test
@Order(21)
void ordersLoadedAfterRestart(){
    FileOrderRepository restarted = new FileOrderRepository(objectmapper, new StorageProperties(tempdir.resolve("orders.json").toString()));
    restarted.load();

    assertThat(restarted.findAll()).hasSize(2);
    assertThat(restarted.existsByExternalOrderId("55555555-5555-4555-8555-555555555555")).isTrue();
    assertThat(restarted.existsByExternalOrderId("22222222-2222-4222-8222-222222222222")).isTrue();
}

    
}
