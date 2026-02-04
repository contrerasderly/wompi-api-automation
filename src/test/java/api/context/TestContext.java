package api.context;

import api.clients.MerchantApiClient;
import api.clients.TransactionApiClient;
import api.models.TransactionResponse;
import io.restassured.response.Response;

/**
 * Contexto de prueba para compartir estado entre los steps de Cucumber.
 * Reemplaza la gestion de memoria del Actor en el patron Screenplay.
 *
 * Usa inyeccion de dependencias de Cucumber - una instancia por escenario.
 */
public class TestContext {

    // API Clients (inicializacion perezosa)
    private MerchantApiClient merchantApiClient;
    private TransactionApiClient transactionApiClient;

    // Tokens almacenados
    private String acceptanceToken;
    private String personalAuthToken;

    // Datos de entrada de la transaccion
    private String phoneNumber;
    private Long amountInCents;
    private String reference;
    private String customerEmail = "contrerasderly@gmail.com";
    private boolean includeAcceptanceToken = true;

    // Datos de respuesta
    private Response lastResponse;
    private String transactionId;
    private String transactionStatus;

    // ==================== Getters de API Clients ====================

    public MerchantApiClient getMerchantApiClient() {
        if (merchantApiClient == null) {
            merchantApiClient = new MerchantApiClient();
        }
        return merchantApiClient;
    }

    public TransactionApiClient getTransactionApiClient() {
        if (transactionApiClient == null) {
            transactionApiClient = new TransactionApiClient();
        }
        return transactionApiClient;
    }

    // ==================== Gestion de Tokens ====================

    public String getAcceptanceToken() {
        return acceptanceToken;
    }

    public void setAcceptanceToken(String acceptanceToken) {
        this.acceptanceToken = acceptanceToken;
    }

    public String getPersonalAuthToken() {
        return personalAuthToken;
    }

    public void setPersonalAuthToken(String personalAuthToken) {
        this.personalAuthToken = personalAuthToken;
    }

    public void storeTokens(MerchantApiClient.TokenPair tokens) {
        this.acceptanceToken = tokens.acceptanceToken();
        this.personalAuthToken = tokens.personalAuthToken();
    }

    // ==================== Datos de Entrada de Transaccion ====================

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Long getAmountInCents() {
        return amountInCents;
    }

    public void setAmountInCents(Long amountInCents) {
        this.amountInCents = amountInCents;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public boolean isIncludeAcceptanceToken() {
        return includeAcceptanceToken;
    }

    public void setIncludeAcceptanceToken(boolean includeAcceptanceToken) {
        this.includeAcceptanceToken = includeAcceptanceToken;
    }

    // ==================== Datos de Respuesta ====================

    public Response getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(Response lastResponse) {
        this.lastResponse = lastResponse;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    // ==================== Metodos Helper ====================

    /**
     * Almacena los datos de la transaccion desde una respuesta exitosa.
     */
    public void storeTransactionData(Response response) {
        this.lastResponse = response;
        if (response.getStatusCode() == 200 || response.getStatusCode() == 201) {
            try {
                TransactionResponse txnResponse = response.as(TransactionResponse.class);
                if (txnResponse.getData() != null) {
                    this.transactionId = txnResponse.getData().getId();
                    this.transactionStatus = txnResponse.getData().getStatus();
                }
            } catch (Exception e) {
                // Si no se puede parsear, dejamos los valores como estan
            }
        }
    }

    /**
     * Reinicia los datos de entrada de la transaccion para una nueva prueba.
     */
    public void resetTransactionInput() {
        this.phoneNumber = null;
        this.amountInCents = null;
        this.reference = null;
        this.customerEmail = "contrerasderly@gmail.com";
        this.includeAcceptanceToken = true;
    }

    /**
     * Obtiene los tokens para la creacion de transaccion, respetando el flag includeAcceptanceToken.
     */
    public MerchantApiClient.TokenPair getTokensForTransaction() {
        if (includeAcceptanceToken) {
            return new MerchantApiClient.TokenPair(acceptanceToken, personalAuthToken);
        }
        return null;
    }
}
