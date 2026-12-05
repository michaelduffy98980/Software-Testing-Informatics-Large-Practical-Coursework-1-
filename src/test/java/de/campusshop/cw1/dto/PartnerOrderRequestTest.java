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

public class PartnerOrderRequestTest {

    private static Validator validator;

    @BeforeAll 
    static void settingValidator(){
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }


// Creating Valid Arguments for each test so that I only need to change one thing preventing duplicates
private static PartnerBuyer validBuyer(){
    return new PartnerBuyer("33333333-3333-4333-8333-333333333333", "Test Name", "test@testing.com");
}

private static PartnerItem validItem(){
    return new PartnerItem("BOOK-1", "TestBookOne", 3, new BigDecimal("10.99"));
}

private static PartnerOrderRequest request(String partnerOrderId, PartnerBuyer buyer, List<PartnerItem> items){
    return new PartnerOrderRequest(partnerOrderId, buyer, items, "partnerA");
}


//All Valid Case
@Test 
void NoViolationsRequest(){
    PartnerOrderRequest request = request("22222222-2222-4222-8222-222222222222", validBuyer(), List.of(validItem()));
    
    Set<ConstraintViolation<PartnerOrderRequest>> violations = validator.validate(request);
    
    assertThat(violations).isEmpty();
}

// All invalid Case
@Test 
void AllViolatedRequest(){
    PartnerOrderRequest request = request("", null, List.of());

    Set<ConstraintViolation<PartnerOrderRequest>> violations = validator.validate(request);

    assertThat(violations).hasSize(3);
}

// Invalid parternOrderID
@Test 
void partnerOrderIdViolation(){
    PartnerOrderRequest request = request("", validBuyer(), List.of(validItem()));

    Set<ConstraintViolation<PartnerOrderRequest>> violations = validator.validate(request);

    assertThat(violations).hasSize(1);
}

// Invalid Buyer
@Test 
void partnerBuyerInvalid(){
    PartnerOrderRequest request = request ("22222222-2222-4222-8222-222222222222", null, List.of(validItem()));

    Set<ConstraintViolation<PartnerOrderRequest>> violations = validator.validate(request);

    assertThat(violations).hasSize(1);

}

// Invalid Items
@Test 
void partnerItemsInvalid(){
    PartnerOrderRequest request = request ("22222222-2222-4222-8222-222222222222", validBuyer(), List.of());

    Set<ConstraintViolation<PartnerOrderRequest>> violations = validator.validate(request);

    assertThat(violations).hasSize(1);
}

//Additional Test I thought of outwith my planner is checking the validItem is correctly taken from the list
@Test
void checknigList(){
    PartnerOrderRequest request = request("22222222-2222-4222-8222-222222222222", validBuyer(), List.of(validItem()));

    assertThat(request.items()).hasSize(1);
    assertThat(request.items()).containsExactly(validItem());

}
    
    
}
