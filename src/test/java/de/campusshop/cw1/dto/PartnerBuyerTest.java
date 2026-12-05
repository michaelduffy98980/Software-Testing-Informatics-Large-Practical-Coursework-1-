package de.campusshop.cw1.dto;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

public class PartnerBuyerTest {

    private static Validator validator;

    @BeforeAll
    static void settingValidtor(){
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

// All Valid Case
@Test
void allValid(){
    PartnerBuyer buyer = new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Testing names", "test@gmail.com");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).isEmpty();
}

// All Invalid Case
@Test
void allInvalid(){
    PartnerBuyer buyer = new PartnerBuyer("", "", "");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).hasSize(3);

}

// Invalid ID
@Test
void invalidId(){
    PartnerBuyer buyer = new PartnerBuyer("", "testing", "testing@yahoo.com");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).hasSize(1);
}

// Invalid Name
@Test
void invalidName(){
    PartnerBuyer buyer = new PartnerBuyer("33333333-3333-4333-8333-333333333543", "", "test@ILP.com");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).hasSize(1);
}
    
// invalid empty email
@Test
void invalidEmailEmpty(){
    PartnerBuyer buyer = new PartnerBuyer("33333333-3333-4333-8333-333333333542", "test", "");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).hasSize(1);
}

//invalid email
@Test
void invalidEmail(){
    PartnerBuyer buyer = new PartnerBuyer("11133333-3333-4333-8333-333333333542", "test", "invalid");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).hasSize(1);
}

// Spotted issue using @email it does not check the .com part. I realise this also will apply with the PartnerOrderRequest since it also uses @Email
@Test
void incorrectWorkingEmail(){
    PartnerBuyer buyer = new PartnerBuyer("11133333-3333-4333-8333-333333333542", "test", "invalid@invalid");

    Set<ConstraintViolation<PartnerBuyer>> violations = validator.validate(buyer);

    assertThat(violations).isEmpty();
}

}
