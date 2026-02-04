package api.clients;

import api.config.WompiConfig;
import api.models.MerchantResponse;
import io.restassured.response.Response;

import java.util.Map;

/**
 * Cliente API para operaciones relacionadas con el comerciante
 */
public class MerchantApiClient extends BaseApiClient {

    private static final String MERCHANTS_ENDPOINT = WompiConfig.MERCHANTS_ENDPOINT;

    /**
     * Obtiene la informacion completa del comerciante.
     *
     * @return MerchantResponse con los datos del comerciante y tokens
     */
    public MerchantResponse getMerchantInfo() {
        Response response = get(MERCHANTS_ENDPOINT, Map.of("public_key", publicKey));
        return response.as(MerchantResponse.class);
    }

    /**
     * Obtiene el token de aceptacion del comerciante.
     *
     * @return El token de aceptacion o null si no esta disponible
     */
    public String getAcceptanceToken() {
        MerchantResponse merchant = getMerchantInfo();
        if (merchant.getData() != null &&
            merchant.getData().getPresignedAcceptance() != null) {
            return merchant.getData().getPresignedAcceptance().getAcceptanceToken();
        }
        return null;
    }

    /**
     * Obtiene el token de autorizacion de datos personales.
     *
     * @return El token de autorizacion personal o null si no esta disponible
     */
    public String getPersonalAuthToken() {
        MerchantResponse merchant = getMerchantInfo();
        if (merchant.getData() != null &&
            merchant.getData().getPresignedPersonalDataAuth() != null) {
            return merchant.getData().getPresignedPersonalDataAuth().getAcceptanceToken();
        }
        return null;
    }

    /**
     * Obtiene ambos tokens (aceptacion y autorizacion personal).
     * @return TokenPair con ambos tokens
     */
    public TokenPair getTokens() {
        MerchantResponse merchant = getMerchantInfo();
        String acceptanceToken = null;
        String personalAuthToken = null;

        if (merchant.getData() != null) {
            if (merchant.getData().getPresignedAcceptance() != null) {
                acceptanceToken = merchant.getData().getPresignedAcceptance().getAcceptanceToken();
            }
            if (merchant.getData().getPresignedPersonalDataAuth() != null) {
                personalAuthToken = merchant.getData().getPresignedPersonalDataAuth().getAcceptanceToken();
            }
        }
        return new TokenPair(acceptanceToken, personalAuthToken);
    }

    public record TokenPair(String acceptanceToken, String personalAuthToken) {}
}
