package de.campusshop.cw1.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.campusshop.cw1.config.StorageProperties;
import de.campusshop.cw1.exception.StorageException;
import de.campusshop.cw1.model.Order;
import jakarta.annotation.PostConstruct;

/**
 * JSON-file backed {@link OrderRepository}.
 *
 * <p>TODO (student): implement file persistence with Jackson {@code ObjectMapper} and
 * {@code Path}/{@code Files} (Week 5; CW1 spec §5). Store <b>all orders in ONE file as a single
 * JSON array</b> — not one file per order. Suggested approach: hold the orders in the in-memory
 * {@code ordersById} map for fast lookup and rewrite the whole array after each mutation, under the
 * {@code lock}. Create the parent directory and an empty {@code []} file if missing; write
 * atomically (temp file + {@code Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)}) so a crash never
 * leaves a half-written store (Appendix D.2). Date serialisation is handled by the {@code ObjectMapper}
 * configuration (Appendix D.3).
 */
@Repository
public class FileOrderRepository implements OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(FileOrderRepository.class);

    private final ObjectMapper objectMapper;
    private final Path storagePath;
    private final Map<String, Order> ordersById = new LinkedHashMap<>();
    private final Object lock = new Object();

    public FileOrderRepository(ObjectMapper objectMapper, StorageProperties properties) {
        this.objectMapper = objectMapper;
        this.storagePath = Path.of(properties.file());
    }

    /** Initialise the store: create parent dir + empty file if needed, then load existing orders. */
    @PostConstruct
    public void load() {
        synchronized (lock) {
            try{

                if (storagePath.getParent() != null) {    
                Files.createDirectories(storagePath.getParent()); 
                }

                if (!Files.exists(storagePath) || Files.size(storagePath) == 0){ 
                    Files.writeString(storagePath, "[]"); 
                }

                List<Order> loaded = objectMapper.readValue(
                    storagePath.toFile(),
                    new TypeReference<List<Order>>() {} 
                );

                for (Order order: loaded){
                    ordersById.put(order.orderId(), order);
                }

            }
            catch (IOException ex) {
                throw new StorageException("Order load failed",ex); 
            }     
        }  
    }

    @Override
    public Order save(Order order) {
        // TODO: implement (and persist to disk) (Completed)
        synchronized (lock) {
            try {
            
                ordersById.put(order.orderId(), order);
 
                Path tempFile = storagePath.resolveSibling(storagePath.getFileName() + ".tmp");
            
                objectMapper.writeValue(tempFile.toFile(), ordersById.values());

            
                Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

                return order;
            }
            
            catch (IOException ex){
                throw new StorageException("Order save failed " + order.orderId(), ex); //error handling
            }
        }
    }

    @Override
    public Optional<Order> findById(String orderId) {
        synchronized (lock){
            return Optional.ofNullable(ordersById.get(orderId));
        }
    }

    @Override
    public List<Order> findAll() {
        synchronized (lock) {
            List<Order> allOrders = ordersById.values().stream().toList();
            return allOrders;
        }
    }

    @Override
    public List<Order> findByCustomerId(String customerId) {
        synchronized (lock){
        List<Order> ordersByCustomerId = ordersById.values().stream().filter(order -> order.customerId().equals(customerId)).toList();
        return ordersByCustomerId;
        }
    }

    @Override
    public boolean deleteById(String orderId) {
        synchronized (lock) {
            try {
                
                    Order remove = ordersById.remove(orderId);

                    if (remove == null) {
                        return false; 
                    }

                    Path tempFile = storagePath.resolveSibling(storagePath.getFileName() + ".tmp");

                    objectMapper.writeValue(tempFile.toFile(), ordersById.values());

                    Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

                    return true;
            }
            catch (IOException ex) {
                throw new StorageException("Order delete failed " + orderId, ex);
            }
        }
    }

    @Override
    public boolean existsByExternalOrderId(String externalOrderId) {
        synchronized (lock) {
            boolean orderExists = ordersById.values().stream().anyMatch(order -> order.externalOrderId().equals(externalOrderId));
            return orderExists;
        }
    }
}
