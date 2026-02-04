package api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

/**
 * Modelo que representa el método de pago para la transacción.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentMethod {

    @JsonProperty("type")
    private String type;

    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("user_type")
    private String userType;

    @JsonProperty("user_legal_id_type")
    private String userLegalIdType;

    @JsonProperty("user_legal_id")
    private String userLegalId;

    @JsonProperty("financial_institution_code")
    private String financialInstitutionCode;

    @JsonProperty("payment_description")
    private String paymentDescription;

    /**
     * Crea un método de pago Nequi.
     */
    public static PaymentMethod nequi(String phoneNumber) {
        return PaymentMethod.builder()
                .type("NEQUI")
                .phoneNumber(phoneNumber)
                .build();
    }
}
