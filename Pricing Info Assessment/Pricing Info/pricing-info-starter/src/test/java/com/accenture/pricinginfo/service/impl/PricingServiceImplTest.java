package com.accenture.pricinginfo.service.impl;

import com.accenture.pricinginfo.dto.PricingForProductResponse;
import com.accenture.pricinginfo.dto.ValidatePricingRequest;
import com.accenture.pricinginfo.dto.ValidatePricingResponse;
import com.accenture.pricinginfo.entity.Pricing;
import com.accenture.pricinginfo.exception.BadRequestException;
import com.accenture.pricinginfo.repository.PricingRepository;
import com.accenture.pricinginfo.repository.productMappingApi.ProductRepository;
import com.accenture.pricinginfo.repository.productMappingApi.dto.ProductIdResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

class PricingServiceImplTest {

    @Mock
    private PricingRepository pricingRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private PricingServiceImpl pricingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetPricing_ValidProductCodeAndValidProductId() {
        String productCode = "123456";
        String productId = "1234567";

        ProductIdResponse productIdResponse = new ProductIdResponse();
        productIdResponse.setProductId(productId);

        Pricing pricing = Pricing.builder(productId, 1, "YEAR").build();

        when(productRepository.getProductId(productCode)).thenReturn(productIdResponse);
        when(pricingRepository.findById(productId)).thenReturn(Optional.of(pricing));

        PricingForProductResponse response = pricingService.getPricing(productCode);

        assertNotNull(response);
        assertEquals(0, new BigDecimal("0.2").compareTo(response.getInterestRate()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(response.getMinDepositAmount()));
        assertEquals(0, new BigDecimal("100000.00").compareTo(response.getMaxDepositAmount()));
        assertEquals("1_YEAR", response.getMinAllowedTerm());

        verify(productRepository, times(1)).getProductId(productCode);
        verify(pricingRepository, times(1)).findById(productId);
    }

    @Test
    void testGetPricing_ValidProductCodeButInvalidProductId() {
        String productCode = "123451";
        String productId = "123451";

        ProductIdResponse productIdResponse = new ProductIdResponse();
        productIdResponse.setProductId(productId);

        when(productRepository.getProductId(productCode)).thenReturn(productIdResponse);
        when(pricingRepository.findById(productId)).thenReturn(Optional.empty());

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> pricingService.getPricing(productCode)
        );

        assertEquals(400, exception.getErrorId());
        assertEquals("Pricing for product code 123451 not found.", exception.getErrorMessage());

        verify(productRepository, times(1)).getProductId(productCode);
        verify(pricingRepository, times(1)).findById(productId);
    }

    @Test
    void testGetPricing_InvalidProductCode() {
        String productCode = "12345";

        when(productRepository.getProductId(productCode)).thenReturn(null);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> pricingService.getPricing(productCode)
        );

        assertEquals(400, exception.getErrorId());
        assertEquals("Product code 12345 not found.", exception.getErrorMessage());

        verify(productRepository, times(1)).getProductId(productCode);
        verify(pricingRepository, never()).findById(anyString());
    }

    @Test
    void testValiddatePricing_CorrectDetails() {
        String productId = "1234567";

        Pricing pricing = Pricing.builder(productId, 1, "YEAR").build();

        ValidatePricingRequest request = new ValidatePricingRequest(
                productId,
                new BigDecimal("0.2"),
                "1_YEAR"
        );

        when(pricingRepository.findById(productId)).thenReturn(Optional.of(pricing));

        ValidatePricingResponse response = pricingService.validatePricing(request);

        assertNotNull(response);
        assertTrue(response.isValid());
        assertEquals("", response.getNotValidReason());

        verify(pricingRepository, times(1)).findById(productId);
    }

    @Test
    void testValidatePricing_InvalidProductId() {
        String productId = "123456";

        ValidatePricingRequest request = new ValidatePricingRequest(
                productId,
                new BigDecimal("0.2"),
                "1_YEAR"
        );

        when(pricingRepository.findById(productId)).thenReturn(Optional.empty());

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> pricingService.validatePricing(request)
        );

        assertEquals(400, exception.getErrorId());
        assertEquals("Product id 123456 not found.", exception.getErrorMessage());

        verify(pricingRepository, times(1)).findById(productId);
    }

    @Test
    void testValidatePricing_ValidProductIdButInvalidInterestRate() {
        String productId = "1234567";

        Pricing pricing = Pricing.builder(productId, 1, "YEAR").build();

        ValidatePricingRequest request = new ValidatePricingRequest(
                productId,
                new BigDecimal("0.3"),
                "1_YEAR"
        );

        when(pricingRepository.findById(productId)).thenReturn(Optional.of(pricing));

        ValidatePricingResponse response = pricingService.validatePricing(request);

        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals("The interest rate is incorrect.", response.getNotValidReason());

        verify(pricingRepository, times(1)).findById(productId);
    }

    @Test
    void testValidatePricing_ValidProductIdButInvalidTerm() {
        String productId = "1234567";

        Pricing pricing = Pricing.builder(productId, 1, "YEAR").build();

        ValidatePricingRequest request = new ValidatePricingRequest(
                productId,
                new BigDecimal("0.2"),
                "1_MONTH"
        );

        when(pricingRepository.findById(productId)).thenReturn(Optional.of(pricing));

        ValidatePricingResponse response = pricingService.validatePricing(request);

        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals("The term is incorrect", response.getNotValidReason());

        verify(pricingRepository, times(1)).findById(productId);
    }
}
