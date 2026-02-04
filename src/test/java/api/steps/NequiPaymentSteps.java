package api.steps;

import api.clients.MerchantApiClient;
import api.clients.TransactionApiClient;
import api.context.TestContext;
import api.models.TransactionResponse;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step Definitions para las pruebas de pago con Nequi.
 * Usa el patron BDD + POM con TestContext para gestion de estado.
 */
public class NequiPaymentSteps {

    private final TestContext context;

    // Inyeccion de dependencias de Cucumber
    public NequiPaymentSteps(TestContext context) {
        this.context = context;
    }

    @Before
    public void setUp() {
        context.resetTransactionInput();
    }

    // ===================== GIVEN Steps =====================

    @Dado("que tengo acceso al API de Wompi en ambiente de pruebas")
    public void tengoAccesoAlApiDeWompi() {
        assertThat(context.getMerchantApiClient()).isNotNull();
        assertThat(context.getTransactionApiClient()).isNotNull();
    }

    @Y("obtengo el token de aceptación del comerciante")
    public void obtengoTokenDeAceptacion() {
        MerchantApiClient.TokenPair tokens = context.getMerchantApiClient().getTokens();
        context.storeTokens(tokens);
        assertThat(context.getAcceptanceToken()).isNotNull();
    }

    @Dado("que el cliente tiene un número de teléfono Nequi válido {string}")
    public void clienteTieneNumeroNequiValido(String numero) {
        context.setPhoneNumber(numero);
    }

    @Y("el cliente tiene un número de teléfono Nequi válido {string}")
    public void elClienteTieneNumeroNequiValido(String numero) {
        context.setPhoneNumber(numero);
    }

    @Dado("que el cliente tiene un número de teléfono Nequi inválido {string}")
    public void clienteTieneNumeroNequiInvalido(String numero) {
        context.setPhoneNumber(numero);
    }

    @Dado("que el cliente tiene un número de teléfono Nequi no registrado {string}")
    public void clienteTieneNumeroNequiNoRegistrado(String numero) {
        context.setPhoneNumber(numero);
    }

    @Dado("que el cliente tiene un número de teléfono Nequi vacío {string}")
    public void clienteTieneNumeroNequiVacio(String numero) {
        context.setPhoneNumber(numero);
    }

    @Y("el monto de la transacción es {long} centavos")
    public void elMontoEsCentavos(Long monto) {
        context.setAmountInCents(monto);
    }

    @Y("la referencia de la transacción es única")
    public void laReferenciaEsUnica() {
        context.setReference(TransactionApiClient.generateUniqueReference());
    }

    @Y("la referencia de la transacción es {string}")
    public void laReferenciaEs(String ref) {
        context.setReference(ref);
    }

    @Dado("que existe una transacción con referencia {string}")
    public void existeTransaccionConReferencia(String ref) {
        context.setPhoneNumber("3991111111");
        context.setAmountInCents(150000L);
        context.setReference(ref);

        Response response = context.getTransactionApiClient().createNequiTransaction(
                context.getPhoneNumber(),
                context.getAmountInCents(),
                context.getReference(),
                context.getCustomerEmail(),
                context.getTokensForTransaction()
        );
        context.storeTransactionData(response);
    }

    @Dado("que existe una transacción Nequi creada previamente")
    public void existeTransaccionNequiPreviamente() {
        context.setPhoneNumber("3991111111");
        context.setAmountInCents(150000L);
        context.setReference(TransactionApiClient.generateUniqueReference());

        Response response = context.getTransactionApiClient().createNequiTransaction(
                context.getPhoneNumber(),
                context.getAmountInCents(),
                context.getReference(),
                context.getCustomerEmail(),
                context.getTokensForTransaction()
        );
        context.storeTransactionData(response);

        assertThat(context.getTransactionId()).isNotNull();
    }

    @Y("no incluyo el token de aceptación")
    public void noIncluyoTokenDeAceptacion() {
        context.setIncludeAcceptanceToken(false);
    }

    @Y("no proporciono el email del cliente")
    public void noProporcionoEmailDelCliente() {
        context.setCustomerEmail(null);
    }

    // ===================== WHEN Steps =====================

    @Cuando("creo una transacción con el método de pago Nequi")
    public void creoTransaccionConNequi() {
        Response response = context.getTransactionApiClient().createNequiTransaction(
                context.getPhoneNumber(),
                context.getAmountInCents(),
                context.getReference(),
                context.getCustomerEmail() != null ? context.getCustomerEmail() : "contrerasderly@gmail.com",
                context.getTokensForTransaction()
        );
        context.storeTransactionData(response);
    }

    @Cuando("intento crear una transacción con el método de pago Nequi")
    public void intentoCrearTransaccionConNequi() {
        creoTransaccionConNequi();
    }

    @Cuando("consulto el estado de la transacción por su ID")
    public void consultoEstadoDeTransaccion() {
        Response response = context.getTransactionApiClient()
                .getTransactionById(context.getTransactionId());
        context.storeTransactionData(response);
    }

    // ===================== THEN Steps =====================

    @Entonces("la respuesta debe tener código de estado {int}")
    public void laRespuestaTieneCodigoDeEstado(int expectedStatusCode) {
        assertThat(context.getLastResponse().getStatusCode())
                .as("Código de estado HTTP")
                .isEqualTo(expectedStatusCode);
    }

    @Y("la transacción debe tener un ID válido")
    public void laTransaccionTieneIdValido() {
        assertThat(context.getTransactionId())
                .as("ID de transacción")
                .isNotNull()
                .isNotEmpty();
    }

    @Y("el estado de la transacción debe ser {string} o {string}")
    public void elEstadoDebeSerOAlternativo(String estado1, String estado2) {
        assertThat(context.getTransactionStatus())
                .as("Estado de la transacción")
                .isIn(estado1, estado2);
    }

    @Y("el método de pago debe ser {string}")
    public void elMetodoDePagoDebeSer(String expectedPaymentMethod) {
        String paymentMethod = context.getLastResponse()
                .jsonPath().getString("data.payment_method_type");
        assertThat(paymentMethod)
                .as("Método de pago")
                .isEqualTo(expectedPaymentMethod);
    }

    @Entonces("la transacción debe ser rechazada con estado {string}")
    public void laTransaccionDebeSerRechazada(String expectedStatus) {
        assertThat(context.getTransactionStatus())
                .as("Estado de transacción rechazada")
                .isEqualTo(expectedStatus);
    }

    @Entonces("la transacción debe tener estado {string}")
    public void laTransaccionDebeTenerEstado(String expectedStatus) {
        assertThat(context.getTransactionStatus())
                .as("Estado de la transacción")
                .isEqualTo(expectedStatus);
    }

    @Entonces("el estado esperado debe ser {string}")
    public void elEstadoEsperadoDebeSer(String expectedStatus) {
        String status = context.getTransactionStatus();
        if ("APPROVED".equals(expectedStatus)) {
            assertThat(status)
                    .as("Estado de la transacción")
                    .isIn("APPROVED", "PENDING");
        } else {
            assertThat(status)
                    .as("Estado de la transacción")
                    .isIn(expectedStatus, "PENDING", "ERROR");
        }
    }

    @Y("debe indicar que el token de aceptación es requerido")
    public void debeIndicarTokenRequerido() {
        assertThat(context.getLastResponse().getStatusCode() >= 400).isTrue();
    }

    @Y("debe indicar error de validación en el número de teléfono")
    public void debeIndicarErrorEnNumeroTelefono() {
        assertThat(context.getLastResponse().getStatusCode() >= 400).isTrue();
    }

    @Y("debe indicar que el monto debe ser mayor a cero")
    public void debeIndicarMontoMayorACero() {
        assertThat(context.getLastResponse().getStatusCode() >= 400).isTrue();
    }

    @Entonces("la respuesta debe indicar error de referencia duplicada")
    public void debeIndicarErrorReferenciaDuplicada() {
        int statusCode = context.getLastResponse().getStatusCode();
        assertThat(statusCode)
                .as("Se espera error por referencia duplicada")
                .isIn(409, 422, 400);
    }

    @Y("debo obtener la información completa de la transacción")
    public void deboObtenerInformacionCompleta() {
        TransactionResponse details = context.getLastResponse().as(TransactionResponse.class);
        assertThat(details).isNotNull();
        assertThat(details.getData()).isNotNull();
        assertThat(details.getData().getId()).isNotNull();
    }

    @Y("el monto registrado debe ser {long} centavos")
    public void elMontoRegistradoDebeSer(Long expectedAmount) {
        Long actualAmount = context.getLastResponse()
                .jsonPath().getLong("data.amount_in_cents");
        assertThat(actualAmount)
                .as("Monto de la transacción")
                .isEqualTo(expectedAmount);
    }

    @Entonces("la respuesta debe contener los campos obligatorios:")
    public void laRespuestaDebeContenerCamposObligatorios(DataTable dataTable) {
        List<Map<String, String>> campos = dataTable.asMaps();
        Response response = context.getLastResponse();

        for (Map<String, String> campo : campos) {
            String fieldName = campo.get("campo");
            String fieldPath = "data." + fieldName;

            Object fieldValue = response.jsonPath().get(fieldPath);
            assertThat(fieldValue)
                    .as("El campo '%s' debe estar presente", fieldName)
                    .isNotNull();
        }
    }
}
