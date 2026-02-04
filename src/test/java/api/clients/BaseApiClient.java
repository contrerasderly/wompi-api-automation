package api.clients;

import api.config.WompiConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Clase base para los clientes de API de Wompi.
 */
public abstract class BaseApiClient {

    protected final String baseUrl;
    protected final String publicKey;
    protected final String privateKey;

    protected BaseApiClient() {
        this.baseUrl = WompiConfig.getBaseUrl();
        this.publicKey = WompiConfig.PUBLIC_KEY;
        this.privateKey = WompiConfig.PRIVATE_KEY;
    }

    protected RequestSpecification getBaseRequest() {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    protected Response get(String endpoint) {
        return getBaseRequest()
                .when()
                .get(baseUrl + endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    protected Response get(String endpoint, Map<String, String> pathParams) {
        RequestSpecification request = getBaseRequest();
        pathParams.forEach(request::pathParam);
        return request
                .when()
                .get(baseUrl + endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    /**
     * Realiza una peticion POST con body y autorizacion con public key.
     */
    protected Response post(String endpoint, Object body) {
        return getBaseRequest()
                .header("Authorization", "Bearer " + publicKey)
                .body(body)
                .when()
                .post(baseUrl + endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    /**
     * Realiza una peticion POST con body y header de autorizacion.
     */
    protected Response postWithAuth(String endpoint, Object body) {
        return getBaseRequest()
                .header("Authorization", "Bearer " + privateKey)
                .body(body)
                .when()
                .post(baseUrl + endpoint)
                .then()
                .log().all()
                .extract().response();
    }

    public String getPublicKey() {
        return publicKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}