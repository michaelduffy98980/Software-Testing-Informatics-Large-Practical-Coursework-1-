package de.campusshop.cw1.model;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class OrderItemTest {


// Good case
@Test
void goodCase(){
    OrderItem item = new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("32.50"));

    assertThat(item.lineTotal()).isEqualByComparingTo("65.00");
}

// Minimum quantity
@Test
void minimumQuantity(){
    OrderItem item = new OrderItem("BOOK-1", "Clean Code", 1, new BigDecimal("32.50"));

    assertThat(item.lineTotal()).isEqualByComparingTo("32.50");
}

// Zero unit price
@Test
void zeroUnitPrice(){
    OrderItem item = new OrderItem("BOOK-1", "Clean Code", 2, new BigDecimal("0"));

    assertThat(item.lineTotal()).isEqualByComparingTo("0");

}

// Decimal Precision
@Test
void decimalPrecision(){
    OrderItem item = new OrderItem("BOOK-1", "Clean Code", 5, new BigDecimal("0.10"));

    assertThat(item.lineTotal()).isEqualByComparingTo("0.50");

}
    
}
