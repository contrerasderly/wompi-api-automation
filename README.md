# Wompi API Integration Tests - Nequi Payment

Pruebas de integración automatizadas para la API de Wompi usando el método de pago **Nequi**.

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 17 LTS | Lenguaje base |
| Maven | 3.x | Gestión de dependencias |
| Cucumber | 7.15.0 | Framework BDD |
| REST Assured | 5.4.0 | Testing de APIs REST |
| JUnit 5 | 5.10.1 | Test Runner |
| Lombok | 1.18.30 | Reducción de boilerplate |
| AssertJ | 3.25.1 | Assertions fluidas |
| Jackson | 2.16.1 | Serialización JSON |

## Patrón de Diseño: BDD + POM (Page Object Model para APIs)

Se implementó el patrón **BDD + POM** adaptado para pruebas de APIs.

### ¿Por qué BDD + POM?

1. **Simplicidad**: Código directo y fácil de entender
2. **Mantenibilidad**: Cambios en la API solo afectan la capa de clients
3. **Reutilización**: Los API Clients son componentes reutilizables
4. **Escalabilidad**: Fácil agregar nuevos métodos de pago
5. **Legibilidad**: Escenarios en Gherkin (español) comprensibles por negocio

## Estructura del Proyecto

```
wompi-api-tests/
├── pom.xml                              # Configuración Maven
├── README.md                            # Documentación
│
└── src/test/
    ├── java/api/
    │   ├── clients/                     # Capa de Clientes API (POM)
    │   │   ├── BaseApiClient.java       # Operaciones HTTP base
    │   │   ├── MerchantApiClient.java   # Obtención de tokens
    │   │   └── TransactionApiClient.java # Crear/consultar transacciones
    │   │
    │   ├── config/
    │   │   └── WompiConfig.java         # Configuración centralizada
    │   │
    │   ├── context/
    │   │   └── TestContext.java         # Estado compartido entre steps
    │   │
    │   ├── models/                      # DTOs (Data Transfer Objects)
    │   │   ├── MerchantResponse.java    # Response del merchant
    │   │   ├── PaymentMethod.java       # Modelo método de pago
    │   │   ├── TransactionRequest.java  # Request de transacción
    │   │   └── TransactionResponse.java # Response de transacción
    │   │
    │   ├── runners/                     # Ejecutores de Cucumber
    │   │   ├── CucumberTestRunner.java  # Runner principal
    │   │   └── SmokeTestRunner.java     # Runner para smoke tests
    │   │
    │   └── steps/
    │       └── NequiPaymentSteps.java   # Implementación de pasos BDD
    │
    └── resources/
        ├── features/
        │   └── nequi_payment.feature    # Escenarios de prueba (Gherkin)
        ├── cucumber.properties
        └── junit-platform.properties
```

## Arquitectura

```
┌─────────────────────────────────────────────────────────────────┐
│                    CAPA DE PRESENTACIÓN                          │
│              features/nequi_payment.feature                      │
│                    (Gherkin en Español)                          │
├─────────────────────────────────────────────────────────────────┤
│                    CAPA DE ORQUESTACIÓN                          │
│  ┌─────────────────────┐    ┌─────────────────────┐             │
│  │  NequiPaymentSteps  │    │     TestContext     │             │
│  │  (Step Definitions) │    │  (Estado compartido)│             │
│  └─────────────────────┘    └─────────────────────┘             │
├─────────────────────────────────────────────────────────────────┤
│                    CAPA DE SERVICIOS (POM)                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐           │
│  │ BaseApi      │  │ MerchantApi  │  │ Transaction  │           │
│  │ Client       │  │ Client       │  │ ApiClient    │           │
│  └──────────────┘  └──────────────┘  └──────────────┘           │
├─────────────────────────────────────────────────────────────────┤
│                    CAPA DE SOPORTE                               │
│  ┌──────────────┐  ┌──────────────┐                             │
│  │   Config     │  │   Models     │                             │
│  │ (WompiConfig)│  │   (DTOs)     │                             │
│  └──────────────┘  └──────────────┘                             │
└─────────────────────────────────────────────────────────────────┘
```

## Ejecutar Pruebas

```bash
# Todas las pruebas
mvn clean test

# Ejecutar runner específico
mvn test -Dtest=CucumberTestRunner

# Solo smoke tests
mvn test -Dtest=SmokeTestRunner

# Por tag específico
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@happy-path"
mvn test -Dcucumber.filter.tags="@validation"
mvn test -Dcucumber.filter.tags="@regression"
```

## Reportes

Los reportes se generan automáticamente en:
- **HTML**: `target/cucumber-reports/cucumber.html`
- **JSON**: `target/cucumber-reports/cucumber.json`

## Datos de Prueba - Nequi

| Número | Resultado Esperado |
|--------|-------------------|
| 3991111111 | APPROVED |
| 3992222222 | DECLINED |
| Otros | PENDING/ERROR |

**Nota**: El monto mínimo permitido es **$1,500 COP** (150000 centavos).

## Escenarios de Prueba (16 Total)

### Happy Path (3 escenarios)
- Crear transacción exitosa con número válido
- Verificar estructura de respuesta
- Consultar estado de transacción existente

### Alternativos (2 escenarios)
- Transacción rechazada por número inválido
- Transacción con error por número no registrado

### Validaciones Negativas (5 escenarios)
- Error sin token de aceptación
- Error con número de teléfono vacío
- Error con monto inválido (0)
- Error con referencia duplicada
- Error sin email del cliente

### Boundary Tests (2 escenarios)
- Transacción con monto mínimo permitido
- Transacción con monto alto

### Data-Driven (4 ejemplos)
- Múltiples combinaciones de teléfono/monto/estado

## Configuración del Ambiente

Las credenciales de prueba están en `WompiConfig.java`:

```java
// URLs
UAT_SANDBOX_BASE_URL = "https://api-sandbox.co.uat.wompi.dev/v1"

// Llaves de prueba
PUBLIC_KEY = "pub_stagtest_g2u0HQd3ZMh05hsSgTS2lUV8t3s4mOt7"
PRIVATE_KEY = "prv_stagtest_5i0ZGIGiFcDQifYsXxvsny7Y37tKqFWg"
INTEGRITY_KEY = "stagtest_integrity_nAIBuqayW70XpUqJS4qf4STYiISd89Fp"
```

## Flujo de una Transacción Nequi

1. **Obtener tokens**: `GET /merchants/{public_key}` → acceptanceToken
2. **Generar firma**: `SHA256(reference + amount + currency + integrity_key)`
3. **Crear transacción**: `POST /transactions` con Authorization Bearer

## Autor

Reto técnico - Automatización API Wompi
