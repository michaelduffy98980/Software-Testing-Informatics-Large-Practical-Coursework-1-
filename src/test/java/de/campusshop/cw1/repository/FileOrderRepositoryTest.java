package de.campusshop.cw1.repository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import de.campusshop.cw1.config.StorageProperties;
import de.campusshop.cw1.exception.StorageException;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.model.OrderItem;
import de.campusshop.cw1.model.OrderStatus;

public class FileOrderRepositoryTest {

    @TempDir 
    Path tempdir;

    private FileOrderRepository repository;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setuo(){
        objectMapper = new ObjectMapper().findAndRegisterModules().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        repository = new FileOrderRepository(objectMapper, new StorageProperties(tempdir.resolve("orders.json").toString()));
        repository.load();
    }

    /*
    load() integration testing
    */

    // Parent Directory Null added after observing JaCoCo report
    @Test
    void noParentDirectory() throws Exception{
        Path file = Path.of("noparent.json");

        FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
        repository.load();

        assertThat(file.getParent()).isNull();
        assertThat(Files.exists(file)).isTrue();
        assertThat(repository.findAll()).isEmpty();

        Files.deleteIfExists(file);
    }

    //ParentDirectory does not exist
    @Test 
    void parentDirectoryDoesNotExist() throws Exception {
        Path file = tempdir.resolve("missing").resolve("orders.json");

        FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
        repository.load();

        assertThat(Files.exists(file.getParent())).isTrue();
        assertThat(Files.readString(file)).isEqualTo("[]");
        assertThat(repository.findAll()).isEmpty();
        
    }

    // File does not exist
    @Test
    void fileDoesNotExist() throws Exception{
        Path file = tempdir.resolve("Neworders.json");
        
        FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
        repository.load();

        assertThat(Files.exists(file)).isTrue();
        assertThat(Files.readString(file)).isEqualTo("[]");
        assertThat(repository.findAll()).isEmpty();
    }

    //File is empty
    @Test
    void fileIsEmpty() throws Exception{
        Path file = tempdir.resolve("orders.json");
        Files.writeString(file, "");


        FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
        repository.load();

        assertThat(repository.findAll()).isEmpty();
        assertThat(Files.readString(file)).isEqualTo("[]");
    }

    // File contains empty array
    @Test 
    void fileContainsEmptyArray() throws Exception{
        Path file = tempdir.resolve("orders.json");
        Files.writeString(file, "[]");

        FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
        repository.load();

        assertThat(Files.readString(file)).isEqualTo("[]");
        assertThat(repository.findAll()).isEmpty();
    }

    //File has one order
    @Test 
    void fileContainsOneOrder() throws Exception{
        Path file = tempdir.resolve("orders.json");
        Files.writeString(file, """
            [
             {"orderId": "11111111-1111-4111-8111-111111111111",
                "externalOrderId": "22222222-2222-4222-8222-222222222222",
                "customerId": "33333333-3333-4333-8333-333333333333",
                "status": "IMPORTED",
                "totalAmount": 73.99,
                "createdAt": "2026-05-01T12:00:00Z",
                "items": [
                    { "sku": "BOOK-1", "name": "Clean Code", "quantity": 2, "unitPrice": 32.50 },
                    { "sku": "USB-CABLE", "name": "USB-C Cable", "quantity": 1, "unitPrice": 8.99 }
                    ]
                }
            ]
            """);

            FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
            repository.load();

            assertThat(repository.findAll()).hasSize(1);
            assertThat(repository.findById("11111111-1111-4111-8111-111111111111")).isPresent();
    }

    // File has multiple orders
    @Test 
    void fileContainsMultipleOrders() throws Exception{
        Path file = tempdir.resolve("orders.json");
        Files.writeString(file, """
            [
             {"orderId": "22111111-1111-4111-8111-111111111111",
                "externalOrderId": "11222222-2222-4222-8222-222222222222",
                "customerId": "11333333-3333-4333-8333-333333333333",
                "status": "IMPORTED",
                "totalAmount": 73.00,
                "createdAt": "2026-06-01T12:00:00Z",
                "items": [
                    { "sku": "BOOK", "name": "Clean", "quantity": 5, "unitPrice": 32.00 },
                    { "sku": "USB", "name": "USB Cable", "quantity": 4, "unitPrice": 8.00 }
                    ]
                },
            
             {"orderId": "11111111-1111-4111-8111-111111111111",
                "externalOrderId": "22222222-2222-4222-8222-222222222222",
                "customerId": "33333333-3333-4333-8333-333333333333",
                "status": "IMPORTED",
                "totalAmount": 73.99,
                "createdAt": "2026-05-01T12:00:00Z",
                "items": [
                    { "sku": "BOOK-1", "name": "Clean Code", "quantity": 2, "unitPrice": 32.50 },
                    { "sku": "USB-CABLE", "name": "USB-C Cable", "quantity": 1, "unitPrice": 8.99 }
                    ]
                }
            ]
            """);

            

            FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));
            repository.load();

            assertThat(repository.findAll()).hasSize(2);
            assertThat(repository.findById("11111111-1111-4111-8111-111111111111")).isPresent();
            assertThat(repository.findById("22111111-1111-4111-8111-111111111111")).isPresent();   
    }

    // File is malformed
    @Test 
    void fileContainsMalformedJson() throws Exception{
        Path file = tempdir.resolve("orders.json");
        Files.writeString(file, """
            [
             {"orderId": "22111111-1111-4111-8111-111111111111",
                "externalOrderId": "11222222-2222-4222-8222-222222222222",
                "customerId": "11333333-3333-4333-8333-333333333333",
                "status": "IMPORTED",
                "totalAmount": 73.00,
                "createdAt": "2026-06-01T12:00:00Z",
                "items": [
                    { "sku": "BOOK", "name": "Clean", "quantity": 5, "unitPrice": 32.00 },
                    { "sku": "USB", "name": "USB Cable", "quantity": 4, "unitPrice": 8.00 }
                    ]
                },
            
             {"orderId": "11111111-1111-4111-8111-111111111111",
                "externalOrderId": "22222222-2222-4222-8222-222222222222",
                "customerId": "33333333-3333-4333-8333-333333333333",
                "status": "IMPORTED",
                "totalAmount": 73.99,
                "createdAt": "2026-05-
            ]
            """);

            FileOrderRepository repository = new FileOrderRepository(objectMapper, new StorageProperties(file.toString()));

            assertThatThrownBy(() -> repository.load()).isInstanceOf(StorageException.class);
            assertThat(repository.findAll()).isEmpty();
        
    }

    /*
    Save() Integration Testing
    */

    //Saving to an empty repository
    @Test
    void savingToAnEmptyRepository() throws Exception{
       Order order = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        repository.save(order);

        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findById("12111111-1111-1111-1111-111111111111")).isPresent();
        assertThat(Files.readString(tempdir.resolve("orders.json"))).contains("12111111-1111-1111-1111-111111111111");

    }

    // Saving to a populated Repository
    @Test 
    void savingToPopulatedRepository() throws Exception{
        Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        Order orderTwo = new Order("33111111-1111-1111-1111-111111111111",
                                "72222222-2222-4222-8222-222222222222",
                                "77333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("70.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOO", "newtest", 1, new BigDecimal("40.00")), 
                                        new OrderItem("test", "testtwo", 3, new BigDecimal("100.00")))
        );

        repository.save(orderOne);
        repository.save(orderTwo);

        assertThat(repository.findAll()).hasSize(2);
        assertThat(repository.findById("33111111-1111-1111-1111-111111111111")).isPresent();
        assertThat(repository.findById("12111111-1111-1111-1111-111111111111")).isPresent();
        assertThat(Files.readString(tempdir.resolve("orders.json"))).contains("33111111-1111-1111-1111-111111111111");
        assertThat(Files.readString(tempdir.resolve("orders.json"))).contains("12111111-1111-1111-1111-111111111111");
    }

    //Saving an order which already exists
    @Test 
    void savingOrderWhichAlreadyExists(){
        Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        Order orderTwo = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.FAILED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        repository.save(orderOne);
        repository.save(orderTwo);

        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findById("12111111-1111-1111-1111-111111111111").get().status()).isEqualTo(OrderStatus.FAILED);
        
    }

    /*
    findById() Integration tests
    */

    //Empty repository
    @Test 
    void lookingForIdWhichIsNotInRepository(){
        assertThat(repository.findById("12111111-1111-1111-1111-111111111111")).isEmpty();
    }

    //Populated Repository with not matching id
    @Test
    void populatedWithNoMatchingId(){
        Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        repository.save(orderOne);

        assertThat(repository.findById("12111111-1111-1111-1111-111111111144")).isEmpty();
    }

    //Populated Repository with matching id
    @Test 
    void populatedWithMatchingId(){
        Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        repository.save(orderOne);

        assertThat(repository.findById("12111111-1111-1111-1111-111111111111")).isPresent();
}

/*
findAll() Integration Tests
*/

//Empty Repository
@Test 
void emptyRepository(){
    assertThat(repository.findAll()).isEmpty();
}

//Populated Repository
@Test 
void populatedRepository(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        Order orderTwo = new Order("33111111-1111-1111-1111-111111111111",
                                "72222222-2222-4222-8222-222222222222",
                                "77333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("70.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOO", "newtest", 1, new BigDecimal("40.00")), 
                                        new OrderItem("test", "testtwo", 3, new BigDecimal("100.00")))
        );

        repository.save(orderOne);
        repository.save(orderTwo);

        assertThat(repository.findAll()).hasSize(2);

}

/*
findByCusomterId Integration tests
*/

//Empty Repository
@Test 
void customerIdEmptyRepository(){
    assertThat(repository.findByCustomerId("33333333-3333-4333-8333-333333333333")).isEmpty();
}

// Populated repository with no match
@Test 
void populatedNoCustomerIdMatch(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.findByCustomerId("33333333-3333-4333-8333-333333333344")).isEmpty();
}

// Popluated with a match
@Test 
void populatedCustomerIdMatch(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.findByCustomerId("33333333-3333-4333-8333-333333333333")).hasSize(1);
}

/*
deleteById() Integration tests
*/

// empty repository
@Test 
void deletingByIdEmptyRepository(){
    assertThat(repository.deleteById("12111111-1111-1111-1111-111111111111")).isFalse();
}

// Populated repository with a match
@Test 
void deleteByIdMatch(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.deleteById("12111111-1111-1111-1111-111111111111")).isTrue();
}

// Populated with no match
@Test
void deleteByIdNoMatch(){
     Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.deleteById("12111111-1111-1111-1111-111111114441")).isFalse();
    
}

/*
existsByExternalId Integration tests
*/

//Empty repository
@Test
void existsByExternalOrderIdEmptyRepository(){
    assertThat(repository.existsByExternalOrderId("12222222-2222-4222-8222-222222222222")).isFalse();
}

//Populated Repositroy with a match
@Test 
void populatedRepoWithExternalIdMatch(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.existsByExternalOrderId("12222222-2222-4222-8222-222222222222")).isTrue();
}

//Populated with no match
@Test 
void populatedRepoWithNoExternalIdMatch(){
    Order orderOne = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

    repository.save(orderOne);

    assertThat(repository.existsByExternalOrderId("12222222-2222-4222-8222-222222222233")).isFalse();
    
}















}
