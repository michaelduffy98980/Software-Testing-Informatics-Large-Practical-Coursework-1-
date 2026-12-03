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

import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.dto.PartnerBuyer;
import de.campusshop.cw1.dto.PartnerItem;
import de.campusshop.cw1.dto.PartnerOrderRequest;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.mapper.OrderMapper;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.model.OrderStatus;
import de.campusshop.cw1.repository.OrderRepository;

/**
 * Unit tests for {@link OrderService} with a <b>mocked</b> {@link OrderRepository} (Week 6).
 *
 * <p>TODO (student): use Mockito to stub the repository and verify the service behaviour. The mock
 * and a fixed {@link Clock} are wired for you below.
 */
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

    @Test
    void importOrderPersistsAndReturnsResponse() {
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        OrderResponse response = service.importOrder(partnerOrder);

        assertThat(response.status()).isEqualTo(OrderStatus.IMPORTED);
        assertThat(response.externalOrderId()).isEqualTo("22222222-2222-4222-8222-222222222222");
        assertThat(response.totalAmount()).isEqualByComparingTo("73.99");
        
    }

    @Test
    void importOrderRejectsDuplicatePartnerOrderId() {
        when(repository.existsByExternalOrderId("22222222-2222-4222-8222-222222222222")).thenReturn(true);

        assertThatThrownBy(() -> service.importOrder(partnerOrder)).isInstanceOf(DuplicateOrderException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("11111111-1111-1111-1111-111111111111")).isInstanceOf(OrderNotFoundException.class);
    }
}
