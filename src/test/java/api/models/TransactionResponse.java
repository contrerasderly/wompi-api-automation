package api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Modelo de respuesta de transacción de Wompi.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionResponse {

    @JsonProperty("data")
    private TransactionData data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TransactionData {

        @JsonProperty("id")
        private String id;

        @JsonProperty("created_at")
        private String createdAt;

        @JsonProperty("finalized_at")
        private String finalizedAt;

        @JsonProperty("amount_in_cents")
        private Long amountInCents;

        @JsonProperty("reference")
        private String reference;

        @JsonProperty("customer_email")
        private String customerEmail;

        @JsonProperty("currency")
        private String currency;

        @JsonProperty("payment_method_type")
        private String paymentMethodType;

        @JsonProperty("payment_method")
        private PaymentMethodResponse paymentMethod;

        @JsonProperty("status")
        private String status;

        @JsonProperty("status_message")
        private String statusMessage;

        @JsonProperty("merchant")
        private Merchant merchant;

        @JsonProperty("redirect_url")
        private String redirectUrl;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentMethodResponse {

        @JsonProperty("type")
        private String type;

        @JsonProperty("phone_number")
        private String phoneNumber;

        @JsonProperty("extra")
        private Object extra;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Merchant {

        @JsonProperty("id")
        private Integer id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("legal_name")
        private String legalName;

        @JsonProperty("contact_name")
        private String contactName;

        @JsonProperty("phone_number")
        private String phoneNumber;

        @JsonProperty("logo_url")
        private String logoUrl;

        @JsonProperty("legal_id_type")
        private String legalIdType;

        @JsonProperty("email")
        private String email;

        @JsonProperty("legal_id")
        private String legalId;
    }
}
