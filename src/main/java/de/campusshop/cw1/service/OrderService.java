package de.campusshop.cw1.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import de.campusshop.cw1.dto.OrderResponse;
import de.campusshop.cw1.dto.PartnerOrderRequest;
import de.campusshop.cw1.exception.DuplicateOrderException;
import de.campusshop.cw1.exception.OrderNotFoundException;
import de.campusshop.cw1.mapper.OrderMapper;
import de.campusshop.cw1.model.Order;
import de.campusshop.cw1.repository.OrderRepository;

/**
 * Coordinates order import, lookup and deletion. Business rules (id generation,
 * duplicate detection, status assignment) live here, not in the controller.
 *
 * <p>TODO (student): implement the methods below. The dependencies are already wired
 * for you via constructor injection.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final OrderMapper mapper;
    private final Clock clock;

    public OrderService(OrderRepository repository, OrderMapper mapper, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * Import a partner order:
     * <ol>
     *   <li>orders are <b>always unique</b> — if {@code repository.existsByExternalOrderId(...)} is
     *       true, reject with a {@code DuplicateOrderException} (maps to {@code 409}) before saving;</li>
     *   <li>generate an {@code orderId} with {@code UUID.randomUUID()};</li>
     *   <li>map the request to an {@code Order} (use {@code mapper} and {@code clock.instant()});</li>
     *   <li>persist it via {@code repository};</li>
     *   <li>return the {@code OrderResponse}.</li>
     * </ol>
     */
    public OrderResponse importOrder(PartnerOrderRequest request) {
        boolean existsAlready = repository.existsByExternalOrderId(request.partnerOrderId());

        if (existsAlready){
            log.warn("Duplicated Order");
            throw new DuplicateOrderException(request.partnerOrderId());
        }

        String orderId = UUID.randomUUID().toString();

        Order orderToDomain = mapper.toDomain(request, orderId, clock.instant());

        Order saveOrder = repository.save(orderToDomain);

        log.info("Imported order orderId={}", orderId);

        return mapper.toResponse(saveOrder);
    }

    /** Return all stored orders as response DTOs. */
    public List<OrderResponse> findAll() {
        return repository.findAll().stream().map(order -> mapper.toResponse(order)).toList();
    }

    /** Return one order by id, or throw {@code OrderNotFoundException} (maps to {@code 404}). */
    public OrderResponse findById(String orderId) {
        Order findOrder = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        return mapper.toResponse(findOrder);
        
    }

    /** Return all orders for a customer (an empty list is valid). */
    public List<OrderResponse> findByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId).stream().map(order -> mapper.toResponse(order)).toList();
    }

    /** Delete an order by id, or throw {@code OrderNotFoundException} if it does not exist. */
    public void deleteById(String orderId) {
        boolean isDeleted = repository.deleteById(orderId);
        
        if (!isDeleted){
            throw new OrderNotFoundException(orderId);
        }
    }
}
