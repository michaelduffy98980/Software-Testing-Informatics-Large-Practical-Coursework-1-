package de.campusshop.cw1.repository;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import de.campusshop.cw1.config.StorageProperties;
import de.campusshop.cw1.exception.StorageException;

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




}
