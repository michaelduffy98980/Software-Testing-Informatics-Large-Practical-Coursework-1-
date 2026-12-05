package de.campusshop.cw1.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.dto.PartnerBuyer;
import de.campusshop.cw1.dto.PartnerItem;
import de.campusshop.cw1.dto.PartnerOrderRequest;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.model.OrderItem;
import de.campusshop.cw1.model.OrderStatus;

class OrderMapperTest {

    private final OrderMapper mapper = new OrderMapper();


    /*
    TotalAmount Testing
    */

    // Single Item
    @Test
    void singelItemAmount(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 1, new BigDecimal("32.50"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());
    
        assertThat(order.totalAmount()).isEqualByComparingTo("32.50");
    }

    // Multiple Items 
    @Test
    void multipleItemAndQuantity(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                                                 new PartnerItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("100"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.totalAmount()).isEqualByComparingTo("165.00");
    }

    // High quantity
    @Test
    void highQuantity(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 100, new BigDecimal("32.50"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.totalAmount()).isEqualByComparingTo("3250.00");
    }

    //zero unit price
    @Test
    void zeroUnitPrice(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 1, new BigDecimal("0"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.totalAmount()).isEqualByComparingTo("0");
    }

    // decimal precision
    @Test
    void decimalPrecision(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 3, new BigDecimal("0.10"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.totalAmount()).isEqualByComparingTo("0.30");
    }

    // Multiple items with one having 0 unit price
    @Test
    void MultipleOneZeroUnitPrice(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 10, new BigDecimal("32.50")), 
                                                                 new PartnerItem("USB-CABLE", "USB-C Cable", 5, new BigDecimal("0"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.totalAmount()).isEqualByComparingTo("325.00");
        
    }

    /*
    toDomain Mapper testing
    */

    // general toDomain mapper test
    @Test
    void toDomainComputesTotalAndCopiesIds() {
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                                                 new PartnerItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99"))),
                                            "partner-a"
                                        );

        Instant time = Instant.parse("2026-05-01T12:00:00Z");
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", time);

        assertThat(order.totalAmount()).isEqualByComparingTo("73.99");
        assertThat(order.externalOrderId()).isEqualTo("22222222-2222-4222-8222-222222222222");
        assertThat(order.customerId()).isEqualTo("33333333-3333-4333-8333-333333333333");
        assertThat(order.status()).isEqualTo(OrderStatus.IMPORTED);
         assertThat(order.orderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(order.createdAt()).isEqualTo(time);
    }

    //One Item Mapper Test
    @Test
    void oneItem(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "12222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33313333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-2", "test", 2, new BigDecimal("32.50"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111411111111", Instant.now());

        assertThat(order.items()).hasSize(1);
        assertThat(order.items().get(0).sku()).isEqualTo("BOOK-2");
        assertThat(order.items().get(0).name()).isEqualTo("test");
        assertThat(order.items().get(0).quantity()).isEqualTo(2);
        assertThat(order.items().get(0).unitPrice()).isEqualByComparingTo("32.50");
    }

    // Multiple items
    @Test
    void multipleItems(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                                                 new PartnerItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.items()).hasSize(2);
        assertThat(order.items().get(0).sku()).isEqualTo("BOOK-1");
        assertThat(order.items().get(1).sku()).isEqualTo("USB-CABLE");
        assertThat(order.items().get(0).name()).isEqualTo("Clean Code");
        assertThat(order.items().get(1).name()).isEqualTo("USB-C Cable");
        assertThat(order.items().get(0).quantity()).isEqualTo(2);
        assertThat(order.items().get(1).quantity()).isEqualTo(1);
        assertThat(order.items().get(0).unitPrice()).isEqualByComparingTo("32.50");
        assertThat(order.items().get(1).unitPrice()).isEqualByComparingTo("8.99");
    }

    //One item with missing name
    @Test
    void oneItemMissingName(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "12222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33313333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", null, 2, new BigDecimal("32.50"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111411111111", Instant.now());

        assertThat(order.items()).hasSize(1);
        assertThat(order.items().get(0).name()).isNull();
        assertThat(order.items().get(0).sku()).isEqualTo("BOOK-1");
    }

    //Multiple item with missing name
    @Test
    void multipleItemMissingName(){
        PartnerOrderRequest partnerOrder = new PartnerOrderRequest( "22222222-2222-4222-8222-222222222222", 
                                            new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Alex Customer", "alex@example.com" ), 
                                            List.of(new PartnerItem("BOOK-1", null, 2, new BigDecimal("32.50")), 
                                                                 new PartnerItem("USB-CABLE", null, 1, new BigDecimal("8.99"))),
                                            "partner-a"
                                        );
        
        Order order = mapper.toDomain(partnerOrder, "11111111-1111-1111-1111-111111111111", Instant.now());

        assertThat(order.items()).hasSize(2);
        assertThat(order.items().get(0).name()).isNull();
        assertThat(order.items().get(0).sku()).isEqualTo("BOOK-1");
        assertThat(order.items().get(1).name()).isNull();
        assertThat(order.items().get(1).sku()).isEqualTo("USB-CABLE");
    }



    /*
    toResponse mapper testing
    */

    // general toResponse mapper test
    @Test
    void toResponseEchoesItems() {
        Instant time = Instant.parse("2026-05-01T12:00:00Z");
        
        Order order = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                time,
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                        new OrderItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99")))
        );

        OrderResponse response = mapper.toResponse(order);

        assertThat(response.orderId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.externalOrderId()).isEqualTo("22222222-2222-4222-8222-222222222222");
        assertThat(response.customerId()).isEqualTo("33333333-3333-4333-8333-333333333333");
        assertThat(response.status()).isEqualTo(OrderStatus.IMPORTED);
        assertThat(response.totalAmount()).isEqualByComparingTo("73.99");
        assertThat(response.createdAt()).isEqualTo(time);


        assertThat(response.items()).hasSize(2);

        assertThat(response.items().get(0).sku()).isEqualTo("BOOK-1");
        assertThat(response.items().get(0).name()).isEqualTo("Clean Code");
        assertThat(response.items().get(0).quantity()).isEqualByComparingTo(2);
        assertThat(response.items().get(0).unitPrice()).isEqualByComparingTo("32.50");

        assertThat(response.items().get(1).sku()).isEqualTo("USB-CABLE");
        assertThat(response.items().get(1).name()).isEqualTo("USB-C Cable");
        assertThat(response.items().get(1).quantity()).isEqualByComparingTo(1);
        assertThat(response.items().get(1).unitPrice()).isEqualByComparingTo("8.99");

    }

    // Order with one item
    @Test
    void oneItemReponse(){
        Order order = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")))
        );
    
    OrderResponse response = mapper.toResponse(order);


    assertThat(response.items()).hasSize(1);
    assertThat(response.items().get(0).sku()).isEqualTo("BOOK-1");
    assertThat(response.items().get(0).name()).isEqualTo("Clean Code");
    assertThat(response.items().get(0).quantity()).isEqualTo(2);
    assertThat(response.items().get(0).unitPrice()).isEqualByComparingTo("32.50");
    }

    //Order with multiple items
    @Test
    void multipleItemResponse(){
        Order order = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50")), 
                                        new OrderItem("USB-CABLE", "USB-C Cable", 1, new BigDecimal("8.99")))
        );

    OrderResponse response = mapper.toResponse(order);


    assertThat(response.items()).hasSize(2);
    assertThat(response.items().get(0).sku()).isEqualTo("BOOK-1");
    assertThat(response.items().get(0).name()).isEqualTo("Clean Code");
    assertThat(response.items().get(0).quantity()).isEqualTo(2);
    assertThat(response.items().get(0).unitPrice()).isEqualByComparingTo("32.50");
    assertThat(response.items().get(1).sku()).isEqualTo("USB-CABLE");
    assertThat(response.items().get(1).name()).isEqualTo("USB-C Cable");
    assertThat(response.items().get(1).quantity()).isEqualTo(1);
    assertThat(response.items().get(1).unitPrice()).isEqualByComparingTo("8.99");

    }

    //Order with missing names  
    @Test
    void orderMissingNames(){
        Order order = new Order("11111111-1111-1111-1111-111111111111",
                                "22222222-2222-4222-8222-222222222222",
                                "33333333-3333-4333-8333-333333333333",
                                OrderStatus.IMPORTED,
                                new BigDecimal("73.99"),
                                Instant.now(),
                                List.of(new OrderItem("BOOK-1", null, 2, new BigDecimal("32.50")))
        );

    OrderResponse response = mapper.toResponse(order);

    assertThat(response.items()).hasSize(1);
    assertThat(response.items().get(0).name()).isNull();
    assertThat(response.items().get(0).sku()).isEqualTo("BOOK-1");
    }
}
