package api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Modelo de respuesta del endpoint de merchants.
 * Contiene el acceptance_token necesario para crear transacciones.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MerchantResponse {

    @JsonProperty("data")
    private MerchantData data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MerchantData {

        @JsonProperty("id")
        private Integer id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("email")
        private String email;

        @JsonProperty("contact_name")
        private String contactName;

        @JsonProperty("phone_number")
        private String phoneNumber;

        @JsonProperty("active")
        private Boolean active;

        @JsonProperty("logo_url")
        private String logoUrl;

        @JsonProperty("legal_name")
        private String legalName;

        @JsonProperty("legal_id_type")
        private String legalIdType;

        @JsonProperty("legal_id")
        private String legalId;

        @JsonProperty("public_key")
        private String publicKey;

        @JsonProperty("accepted_currencies")
        private String[] acceptedCurrencies;

        @JsonProperty("fraud_javascript_key")
        private String fraudJavascriptKey;

        @JsonProperty("fraud_groups")
        private Object[] fraudGroups;

        @JsonProperty("accepted_payment_methods")
        private String[] acceptedPaymentMethods;

        @JsonProperty("payment_methods")
        private Object[] paymentMethods;

        @JsonProperty("presigned_acceptance")
        private PresignedAcceptance presignedAcceptance;

        @JsonProperty("presigned_personal_data_auth")
        private PresignedAcceptance presignedPersonalDataAuth;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PresignedAcceptance {

        @JsonProperty("acceptance_token")
        private String acceptanceToken;

        @JsonProperty("permalink")
        private String permalink;

        @JsonProperty("type")
        private String type;
    }
}
