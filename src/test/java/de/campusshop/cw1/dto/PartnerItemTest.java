package de.campusshop.cw1.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;



public class PartnerItemTest {

    private static Validator validator;

    @BeforeAll
    static void settingValidtor(){
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }
    
//All valid case
@Test
void NoViolationRequest(){
    PartnerItem item = new PartnerItem("BOOK-1", "Test Item", 1, new BigDecimal("10.99"));
    
    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);
    
    assertThat(violations).isEmpty();

}

// All Invalid Case
@Test
void allViolationRequest(){
    PartnerItem item = new PartnerItem("", "", 0, null);

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(3);
}

// Invalid sku
@Test
void invalidSku(){
    PartnerItem item = new PartnerItem("", "test",  1, new BigDecimal("10.50"));

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(1);
}

// empty names are allowed no @notblank in file
@Test
void emptyName(){
    PartnerItem item = new PartnerItem("test", "", 1, new BigDecimal("6.99"));

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).isEmpty();
}

//invalid quantity 0
@Test
void invalidQuantityZero(){
    PartnerItem item = new PartnerItem("BOOK-1", "Test Name", 0, new BigDecimal("20.50"));
 
    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(1);
}

// Invalid quantity negative
@Test
void invalidQuantityNegative(){
    PartnerItem item = new PartnerItem("BOOK-1", "Test", -10, new BigDecimal("10.40"));

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(1);
    
}

// Invalid unitPrice null
@Test
void invalidUnitPriceNul(){
    PartnerItem item = new PartnerItem("BOOK-1", "test", 4, null);

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(1);
}

// Invalid unitPrice negative
@Test
void invalidUnitPriceNegative(){
    PartnerItem item = new PartnerItem("book", "hello", 3, new BigDecimal("-5"));
    
    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).hasSize(1);
}

// Valid unitPrice Zero
@Test
void validUnitPriceZero(){
    PartnerItem item = new PartnerItem("book", "hello", 3, new BigDecimal("0"));

    Set<ConstraintViolation<PartnerItem>> violations = validator.validate(item);

    assertThat(violations).isEmpty();
}
}
