package api.clients;

import api.config.WompiConfig;
import api.models.PaymentMethod;
import api.models.TransactionRequest;
import api.models.TransactionResponse;
import io.restassured.response.Response;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.UUID;

/**
* Maneja la creacion y consulta de transacciones
*/
public class TransactionApiClient extends BaseApiClient {

    private static final String TRANSACTIONS_ENDPOINT = WompiConfig.TRANSACTIONS_ENDPOINT;
    private static final String TRANSACTION_BY_ID_ENDPOINT = WompiConfig.TRANSACTION_BY_ID_ENDPOINT;

    /**
     * Crea una transaccion Nequi con los parametros especificados
     *
     * @param phoneNumber       Numero de telefono Nequi
     * @param amountInCents     Monto de la transaccion en centavos
     * @param reference         Referencia unica de la transaccion
     * @param customerEmail     Email del cliente
     * @param acceptanceToken   Token de aceptacion del comerciante (puede ser null)
     * @param personalAuthToken Token de autorizacion personal (puede ser null)
     * @return Response de la API
     */
    public Response createNequiTransaction(
            String phoneNumber,
            Long amountInCents,
            String reference,
            String customerEmail,
            String acceptanceToken,
            String personalAuthToken) {

        String signature = generateSignature(reference, amountInCents, WompiConfig.CURRENCY_COP);

        TransactionRequest.TransactionRequestBuilder builder = TransactionRequest.builder()
                .amountInCents(amountInCents)
                .currency(WompiConfig.CURRENCY_COP)
                .customerEmail(customerEmail)
                .reference(reference)
                .signature(signature)
                .paymentMethod(PaymentMethod.nequi(phoneNumber));

        if (acceptanceToken != null) {
            builder.acceptanceToken(acceptanceToken);
        }
        if (personalAuthToken != null) {
            builder.acceptPersonalAuth(personalAuthToken);
        }

        return post(TRANSACTIONS_ENDPOINT, builder.build());
    }

    /**
     * Crea una transaccion Nequi usando TokenPair
     *
     * @param phoneNumber   Numero de telefono Nequi
     * @param amountInCents Monto de la transaccion en centavos
     * @param reference     Referencia unica de la transaccion
     * @param customerEmail Email del cliente
     * @param tokens        Par de tokens del MerchantApiClient
     * @return Response de la API
     */
    public Response createNequiTransaction(
            String phoneNumber,
            Long amountInCents,
            String reference,
            String customerEmail,
            MerchantApiClient.TokenPair tokens) {

        return createNequiTransaction(
                phoneNumber,
                amountInCents,
                reference,
                customerEmail,
                tokens != null ? tokens.acceptanceToken() : null,
                tokens != null ? tokens.personalAuthToken() : null
        );
    }

    /**
     * Consulta una transaccion por su ID.
     *
     * @param transactionId El ID de la transaccion a consultar
     * @return Response de la API
     */
    public Response getTransactionById(String transactionId) {
        return get(TRANSACTION_BY_ID_ENDPOINT, Map.of("id", transactionId));
    }

    /**
     * Parsea la respuesta a un objeto TransactionResponse.
     *
     * @param response La respuesta de la API
     * @return TransactionResponse parseado o null si falla
     */
    public TransactionResponse parseTransactionResponse(Response response) {
        if (response.getStatusCode() == 200 || response.getStatusCode() == 201) {
            return response.as(TransactionResponse.class);
        }
        return null;
    }

    /**
     * Genera una referencia de transaccion unica
     * @return 
     */
    public static String generateUniqueReference() {
        return "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Genera la firma de integridad para la transaccion.
     * Formula: SHA256(reference + amount_in_cents + currency + integrity_key)
     *
     * @param reference     Referencia de la transaccion
     * @param amountInCents Monto en centavos
     * @param currency      Moneda
     * @return Firma SHA256 en formato hexadecimal
     */
    private String generateSignature(String reference, Long amountInCents, String currency) {
        try {
            String data = reference + amountInCents + currency + WompiConfig.INTEGRITY_KEY;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generando firma de integridad", e);
        }
    }
}