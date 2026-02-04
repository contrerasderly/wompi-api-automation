# language: es
@nequi @payment @api
Característica: Transacciones con método de pago Nequi
  Como comercio afiliado a Wompi
  Quiero realizar transacciones usando el método de pago Nequi
  Para permitir a mis clientes pagar desde su aplicación móvil

  Antecedentes:
    Dado que tengo acceso al API de Wompi en ambiente de pruebas
    Y obtengo el token de aceptación del comerciante

  # ============================================
  # ESCENARIOS EXITOSOS (Happy Path)
  # ============================================

  @smoke @happy-path
  Escenario: Crear transacción exitosa con Nequi usando número válido
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 201
    Y la transacción debe tener un ID válido
    Y el estado de la transacción debe ser "PENDING" o "APPROVED"
    Y el método de pago debe ser "NEQUI"

  @regression @happy-path
  Escenario: Verificar estructura de respuesta de transacción Nequi aprobada
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 200000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces la respuesta debe contener los campos obligatorios:
      | campo                | tipo    |
      | id                   | string  |
      | created_at           | string  |
      | amount_in_cents      | integer |
      | reference            | string  |
      | currency             | string  |
      | payment_method_type  | string  |
      | status               | string  |

  @regression @happy-path
  Escenario: Consultar estado de transacción Nequi existente
    Dado que existe una transacción Nequi creada previamente
    Cuando consulto el estado de la transacción por su ID
    Entonces la respuesta debe tener código de estado 200
    Y debo obtener la información completa de la transacción

  # ============================================
  # ESCENARIOS ALTERNATIVOS (Edge Cases)
  # ============================================

  @regression @alternative
  Escenario: Transacción Nequi rechazada por número inválido
    Dado que el cliente tiene un número de teléfono Nequi inválido "3992222222"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces el estado de la transacción debe ser "PENDING" o "DECLINED"

  @regression @alternative
  Escenario: Transacción Nequi con error por número no registrado
    Dado que el cliente tiene un número de teléfono Nequi no registrado "3001234567"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces el estado de la transacción debe ser "PENDING" o "ERROR"

  # ============================================
  # ESCENARIOS DE VALIDACIÓN
  # ============================================

  @validation @negative
  Escenario: Error al crear transacción sin token de aceptación
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Pero no incluyo el token de aceptación
    Cuando intento crear una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 422
    Y debe indicar que el token de aceptación es requerido

  @validation @negative
  Escenario: Error al crear transacción con número de teléfono vacío
    Dado que el cliente tiene un número de teléfono Nequi vacío ""
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Cuando intento crear una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 422
    Y debe indicar error de validación en el número de teléfono

  @validation @negative
  Escenario: Error al crear transacción con monto inválido
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 0 centavos
    Y la referencia de la transacción es única
    Cuando intento crear una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 422
    Y debe indicar que el monto debe ser mayor a cero

  @validation @negative
  Escenario: Error al crear transacción con referencia duplicada
    Dado que existe una transacción con referencia "REF-DUPLICADA-001"
    Y el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es "REF-DUPLICADA-001"
    Cuando intento crear una transacción con el método de pago Nequi
    Entonces la respuesta debe indicar error de referencia duplicada

  @validation @negative
  Escenario: Error al crear transacción sin email del cliente
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 150000 centavos
    Y no proporciono el email del cliente
    Cuando intento crear una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 422

  # ============================================
  # ESCENARIOS DE MONTOS LÍMITE
  # ============================================

  @regression @boundary
  Escenario: Transacción Nequi con monto mínimo permitido
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 150000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 201
    Y el monto registrado debe ser 150000 centavos

  @regression @boundary
  Escenario: Transacción Nequi con monto alto
    Dado que el cliente tiene un número de teléfono Nequi válido "3991111111"
    Y el monto de la transacción es 100000000 centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces la respuesta debe tener código de estado 201
    Y el monto registrado debe ser 100000000 centavos

  # ============================================
  # ESCENARIOS CON DATA TABLE (Outline)
  # ============================================

  @regression @data-driven
  Esquema del escenario: Crear transacciones Nequi con diferentes montos
    Dado que el cliente tiene un número de teléfono Nequi válido "<telefono>"
    Y el monto de la transacción es <monto> centavos
    Y la referencia de la transacción es única
    Cuando creo una transacción con el método de pago Nequi
    Entonces el estado esperado debe ser "<estado_esperado>"

    Ejemplos:
      | telefono   | monto    | estado_esperado |
      | 3991111111 | 150000   | APPROVED        |
      | 3991111111 | 200000   | APPROVED        |
      | 3991111111 | 500000   | APPROVED        |
      | 3992222222 | 150000   | DECLINED        |