package de.campusshop.cw1.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;

import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.dto.PartnerBuyer;
import de.campusshop.cw1.dto.PartnerItem;
import de.campusshop.cw1.dto.PartnerOrderRequest;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.mapper.OrderMapper;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.model.OrderItem;
import de.campusshop.cw1.model.OrderStatus;
import de.campusshop.cw1.repository.OrderRepository;


@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    private OrderService service;

    private final Clock clock = Clock.fixed(Instant.parse("2026-05-01T12:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new OrderService(repository, new OrderMapper(), clock);
    }

    private PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                               new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                               List.of(new PartnerItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                                        new PartnerItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99"))),
                                            "partner-a"
                                        );
    /*
    importOrder() testing
    */

    // Importing a new unique order
    @Test
    void importOrderPersistsAndReturnsResponse() {
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        OrderResponse response = service.importOrder(partnerOrder);

        assertThat(response.status()).isEqualTo(OrderStatus.IMPORTED);
        assertThat(response.externalOrderId()).isEqualTo("22222222-2222-4222-8222-222222222222");
        assertThat(response.totalAmount()).isEqualByComparingTo("73.99");
        assertThat(response.orderId()).isNotNull();
        assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-05-01T12:00:00Z"));
        verify(repository).save(any(Order.class));


        
    }

    // Importing two duplicate orders and are not saved to JSON
    @Test
    void importOrderRejectsDuplicatePartnerOrderId() {
        when(repository.existsByExternalOrderId("22222222-2222-4222-8222-222222222222")).thenReturn(true);

        assertThatThrownBy(() -> service.importOrder(partnerOrder)).isInstanceOf(DuplicateOrderException.class);

        verify(repository, never()).save(any());
    }

    // Two imported orders have differnet UUID's
    @Test
    void uniqueUuid(){
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        PartnerOrderRequest newOrder = new PartnerOrderRequest( "11112222-2222-4222-8222-222222222222", 
                                               new PartnerBuyer("11113333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                               List.of(new PartnerItem("BOOK-5", "Testing", 6, new BigDecimal("10.00"))),
                                            "partner-b"
                                        );
            
        OrderResponse responseOne = service.importOrder(partnerOrder);
        OrderResponse responseTwo = service.importOrder(newOrder);

        assertThat(responseOne.orderId()).isNotEqualTo(responseTwo.orderId());
        assertThat(UUID.fromString(responseOne.orderId())).isNotNull();
        assertThat(UUID.fromString(responseTwo.orderId())).isNotNull();

    }

    /*
    findAll() unit testing
    */

    // Multipe orders are stored
    @Test
    void multipleOrdersStored(){
        Order orderOne = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")))
        );

        Order orderTwo = new Order("22111111-1111-1111-1111-111111111111",
                                "33222222-2222-4222-8222-222222222222",
                                "44333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "Testing", 4, new BigDecimal("40.50")))
        );

        when(repository.findAll()).thenReturn(List.of(orderOne, orderTwo));

        List<OrderResponse> response = service.findAll();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).orderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.get(1).orderId()).isEqualTo("22111111-1111-1111-1111-111111111111");  
    }

    // No stored orders
    @Test
    void noOrderStored(){
        when(repository.findAll()).thenReturn(List.of());

        List<OrderResponse> response = service.findAll();

        assertThat(response).isEmpty();
    }

    /*
    findById()
    */

    // Valid Id provided
    @Test
    void findByIdFound(){
        Order order = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                        new OrderItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99")))
        );

        when(repository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));

        OrderResponse response = service.findById("11111111-1111-1111-1111-111111111111");

        assertThat(response.orderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
    }

    // Invalid ID provided
    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("11111111-1111-1111-1111-111111111111")).isInstanceOf(OrderNotFoundException.class);
    }


    /*
    findByCustomerId() unit testing
    */

    // valid customer Id with multiple orders
    @Test
    void customerIdWithMultipleOrders(){
        Order customerOrderOne = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                        new OrderItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99")))
        );

        Order customerOrderTwo = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        when(repository.findByCustomerId("33333333-3333-4333-8333-333333333333")).thenReturn(List.of(customerOrderOne, customerOrderTwo));

        List<OrderResponse> orders = service.findByCustomerId("33333333-3333-4333-8333-333333333333");

        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).orderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(orders.get(0).customerId()).isEqualTo("33333333-3333-4333-8333-333333333333");
        assertThat(orders.get(1).orderId()).isEqualTo("12111111-1111-1111-1111-111111111111");
        assertThat(orders.get(1).customerId()).isEqualTo("33333333-3333-4333-8333-333333333333");
    }

    //Valid customer ID with one order
    @Test
    void customerIDwithOneOrder(){

        Order customerOrder = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        when(repository.findByCustomerId("33333333-3333-4333-8333-333333333333")).thenReturn(List.of(customerOrder));

        List<OrderResponse> orders = service.findByCustomerId("33333333-3333-4333-8333-333333333333");

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).orderId()).isEqualTo("12111111-1111-1111-1111-111111111111");
        assertThat(orders.get(0).customerId()).isEqualTo("33333333-3333-4333-8333-333333333333");
    }

    // Valid customer with no orders
    @Test
    void validCustomerWithNoOrders(){
        when(repository.findByCustomerId("33333333-3333-4333-8333-333333333333")).thenReturn(List.of());

        List<OrderResponse> orders = service.findByCustomerId("33333333-3333-4333-8333-333333333333");

        assertThat(orders).isEmpty();

    }

    //Invalid CustomerId()
    @Test
    void invalidCustomerId(){
        Order customerOrder = new Order("12111111-1111-1111-1111-111111111111",
                                "12222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("50.00"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-2", "test", 4, new BigDecimal("40.00")), 
                                        new OrderItem("test object", "test", 5, new BigDecimal("10.00")))
        );

        when(repository.findByCustomerId("UNKNOWN")).thenReturn(List.of());

        List<OrderResponse> orders = service.findByCustomerId("UNKNOWN");

        assertThat(orders).isEmpty();

    }

    /*
    deleteById() unit test  
    */

    // valid orderId delete
    @Test
    void validIdOrderDelete(){
        when(repository.deleteById("12111111-1111-1111-1111-111111111111")).thenReturn(true);

        service.deleteById("12111111-1111-1111-1111-111111111111");

        verify(repository).deleteById("12111111-1111-1111-1111-111111111111");
    }

    @Test
    void invalidOrderIdDelete(){
        when(repository.deleteById("12111111-1111-1111-1111-111111111111")).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById("12111111-1111-1111-1111-111111111111")).isInstanceOf(OrderNotFoundException.class);
    }
}
