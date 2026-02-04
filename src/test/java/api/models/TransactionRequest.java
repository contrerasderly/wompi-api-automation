package api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

/**
 * Modelo para crear una transacción en Wompi.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRequest {

    @JsonProperty("amount_in_cents")
    private Long amountInCents;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("customer_email")
    private String customerEmail;

    @JsonProperty("reference")
    private String reference;

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;

    @JsonProperty("acceptance_token")
    private String acceptanceToken;

    @JsonProperty("accept_personal_auth")
    private String acceptPersonalAuth;

    @JsonProperty("signature")
    private String signature;

    @JsonProperty("customer_data")
    private CustomerData customerData;

    @JsonProperty("redirect_url")
    private String redirectUrl;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CustomerData {
        @JsonProperty("phone_number")
        private String phoneNumber;

        @JsonProperty("full_name")
        private String fullName;

        @JsonProperty("legal_id")
        private String legalId;

        @JsonProperty("legal_id_type")
        private String legalIdType;
    }
}
