package com.accenture.pricinginfo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"notValidReason", "isValid"})
public class ValidatePricingResponse {
    @JsonProperty("isValid")
    private boolean isValid;
    private String notValidReason;

    public ValidatePricingResponse() {
    }

    public ValidatePricingResponse(boolean isValid, String notValidReason) {
        this.isValid = isValid;
        this.notValidReason = notValidReason;
    }

    @JsonProperty("isValid")
    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean valid) {
        isValid = valid;
    }

    public String getNotValidReason() {
        return notValidReason;
    }

    public void setNotValidReason(String notValidReason) {
        this.notValidReason = notValidReason;
    }
}
