package de.campusshop.cw1.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Component;

import de.campusshop.cw1.dto.OrderItemResponse;
import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.dto.PartnerOrderRequest;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.model.OrderItem;
import de.campusshop.cw1.model.OrderStatus;



/**
 * Manual mapper that keeps transformation logic out of the controller and service.
 * (Week 2 shows both manual and MapStruct mappers; a manual mapper is clearer here
 * because the total is computed.)
 *
 * <p>TODO (student): implement the two mapping methods.
 */
@Component
public class OrderMapper {

    /**
     * Build a new internal {@link Order} from a validated partner request:
     * copy {@code partnerOrderId} → {@code externalOrderId} and {@code buyer.id} → {@code customerId},
     * map each item, compute {@code totalAmount} as the sum of {@code quantity * unitPrice},
     * set status {@code IMPORTED} and use the supplied {@code orderId}/{@code createdAt}.
     */
    public Order toDomain(PartnerOrderRequest request, String orderId, Instant createdAt) {
        BigDecimal totalAmount = request.items().stream().map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<OrderItem> items = request.items().stream().map(item -> new OrderItem(item.sku(), item.name(), item.quantity(), item.unitPrice())).toList();

        return new Order(
            orderId,
            request.partnerOrderId(),
            request.buyer().id(),
            OrderStatus.IMPORTED,
            totalAmount,
            createdAt,
            items
        );
    }

    /** Map an internal {@link Order} to its API response DTO. */
    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> orderItems = order.items().stream().map(item -> new OrderItemResponse(item.sku(), item.name(), item.quantity(), item.unitPrice())).toList();
        return new OrderResponse(
            order.orderId(),
            order.externalOrderId(),
            order.customerId(),
            order.status(),
            order.totalAmount(),
            order.createdAt(),
            orderItems
        );
    }
}
