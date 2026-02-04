package api.config;

/**
 * Configuración centralizada para la API de Wompi.
 * Contiene las URLs base, llaves de autenticación y endpoints.
 */
public final class WompiConfig {

    private WompiConfig() {
        // Utility class
    }

    // URLs de ambiente
    public static final String UAT_BASE_URL = "https://api.co.uat.wompi.dev/v1";
    public static final String UAT_SANDBOX_BASE_URL = "https://api-sandbox.co.uat.wompi.dev/v1";

    // Llaves de prueba (stagtest)
    public static final String PUBLIC_KEY = "pub_stagtest_g2u0HQd3ZMh05hsSgTS2lUV8t3s4mOt7";
    public static final String PRIVATE_KEY = "prv_stagtest_5i0ZGIGiFcDQifYsXxvsny7Y37tKqFWg";
    public static final String EVENTS_KEY = "stagtest_events_2PDUmhMywUkvb1LvxYnayFbmofT7w39N";
    public static final String INTEGRITY_KEY = "stagtest_integrity_nAIBuqayW70XpUqJS4qf4STYiISd89Fp";

    // Endpoints
    public static final String MERCHANTS_ENDPOINT = "/merchants/{public_key}";
    public static final String TRANSACTIONS_ENDPOINT = "/transactions";
    public static final String TRANSACTION_BY_ID_ENDPOINT = "/transactions/{id}";

    // Datos de prueba Nequi
    public static final String NEQUI_APPROVED_PHONE = "3991111111";
    public static final String NEQUI_DECLINED_PHONE = "3992222222";

    // Moneda
    public static final String CURRENCY_COP = "COP";

    // Timeouts (en milisegundos)
    public static final int CONNECTION_TIMEOUT = 30000;
    public static final int READ_TIMEOUT = 30000;

    /**
     * Obtiene la URL base según el ambiente configurado.
     */
    public static String getBaseUrl() {
        String env = System.getProperty("wompi.env", "sandbox");
        return "sandbox".equalsIgnoreCase(env) ? UAT_SANDBOX_BASE_URL : UAT_BASE_URL;
    }
}
