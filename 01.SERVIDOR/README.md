# 🏦 MASHUP EUREKABANK - Sistema Bancario con Control de Concurrencia

## 📋 Descripción del Proyecto

Sistema bancario desarrollado con Spring Boot que implementa control de concurrencia para gestionar transacciones financieras simultáneas en múltiples ventanillas (cajeros). El sistema garantiza la **exclusión mutua**, **consistencia** y **actualización en tiempo real** mediante WebSockets.

### 🎯 Características Principales

- ✅ **Control de Concurrencia**: Bloqueo de cuentas durante transacciones
- ✅ **WebSocket**: Actualización en tiempo real de estados de cuentas
- ✅ **API REST**: Endpoints para depósitos, retiros y transferencias
- ✅ **Arquitectura SOA**: Separación clara de responsabilidades
- ✅ **Frontend Interactivo**: Interfaz con indicadores visuales (verde/rojo)
- ✅ **Pruebas Unitarias**: Cobertura de lógica crítica

---

## 🏗️ Arquitectura del Sistema

### Capas de la Aplicación

```
├── Controller (Capa de Presentación)
│   ├── AccountController
│   ├── TransactionController
│   ├── LockController
│   └── HealthController
│
├── Service (Capa de Negocio)
│   ├── CuentaService
│   ├── TransaccionService
│   ├── AccountLockService ⭐ (Control de Concurrencia)
│   └── WebSocketNotificationService
│
├── Repository (Capa de Datos)
│   ├── CuentaRepository
│   ├── MovimientoRepository
│   ├── ClienteRepository
│   └── EmpleadoRepository
│
└── Entity (Modelo de Datos)
    ├── Cuenta
    ├── Cliente
    ├── Movimiento
    ├── TipoMovimiento
    ├── Empleado
    └── Moneda
```

### Patrones de Diseño Utilizados

1. **Repository Pattern**: Abstracción de la capa de datos
2. **DTO Pattern**: Transferencia de datos entre capas
3. **Service Layer Pattern**: Lógica de negocio centralizada
4. **Singleton Pattern**: AccountLockService con estado compartido
5. **Observer Pattern**: WebSocket para notificaciones en tiempo real

---

## 🔧 Tecnologías Utilizadas

### Backend
- **Spring Boot 4.0.2** - Framework principal
- **Spring Data JPA** - Persistencia de datos
- **MySQL 8** - Base de datos
- **WebSocket (STOMP)** - Comunicación en tiempo real
- **Lombok** - Reducción de código boilerplate
- **JUnit 5** - Pruebas unitarias
- **Mockito** - Mocking para tests

### Frontend
- **HTML5/CSS3** - Estructura y estilos
- **JavaScript ES6+** - Lógica del cliente
- **SockJS + STOMP.js** - Cliente WebSocket

---

## � Documentación de API con Swagger

La API está completamente documentada con **Swagger/OpenAPI 3.0**:

- **Swagger UI (Interfaz Interactiva)**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

### Características de Swagger UI:
- 🔍 Explorar todos los endpoints disponibles
- 📝 Ver detalles de requests y responses
- ✅ Probar las APIs directamente desde el navegador
- 📋 Esquemas de datos (DTOs) documentados
- 🎯 Ejemplos de uso para cada endpoint

---

## �📡 API REST Endpoints

### Cuentas

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/accounts` | Listar todas las cuentas activas |
| GET | `/api/accounts/{id}` | Obtener cuenta específica |
| GET | `/api/accounts/{id}/transactions` | Historial de transacciones |

### Transacciones

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/transactions/deposit` | Realizar depósito |
| POST | `/api/transactions/withdraw` | Realizar retiro |
| POST | `/api/transactions/transfer` | Realizar transferencia |

#### Ejemplo Request - Depósito
```json
{
  "codigoCuenta": "00000001",
  "monto": 500.00,
  "codigoEmpleado": "0001",
  "descripcion": "Depósito en efectivo"
}
```

#### Ejemplo Request - Retiro
```json
{
  "codigoCuenta": "00000001",
  "monto": 300.00,
  "codigoEmpleado": "0001",
  "claveCuenta": "123456"
}
```

#### Ejemplo Request - Transferencia
```json
{
  "codigoCuentaOrigen": "00000001",
  "codigoCuentaDestino": "00000002",
  "monto": 200.00,
  "codigoEmpleado": "0001",
  "claveCuentaOrigen": "123456"
}
```

### Bloqueos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/locks/acquire` | Adquirir bloqueo de cuenta |
| POST | `/api/locks/release` | Liberar bloqueo de cuenta |
| GET | `/api/locks` | Obtener todos los bloqueos activos |
| GET | `/api/locks/{codigoCuenta}` | Verificar estado de bloqueo |

### Monitoreo

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/health` | Health check del sistema |

---

## 🔐 Control de Concurrencia

### AccountLockService - Componente Clave

El servicio `AccountLockService` implementa un mecanismo **thread-safe** para gestionar bloqueos:

```java
// Estructura de datos concurrente
private final ConcurrentHashMap<String, LockInfo> accountLocks;

// Métodos sincronizados
public synchronized boolean acquireLock(String codigoCuenta, String codigoEmpleado)
public synchronized boolean releaseLock(String codigoCuenta, String codigoEmpleado)
```

### Flujo de Transacción con Bloqueo

1. **Cajero inicia operación** → Sistema intenta adquirir bloqueo
2. **Bloqueo adquirido** → Cuenta marcada en rojo para otros cajeros
3. **Notificación WebSocket** → Todos los cajeros ven el cambio
4. **Transacción ejecutada** → Se actualiza saldo y movimientos
5. **Bloqueo liberado** → Cuenta vuelve a verde
6. **Notificación WebSocket** → Estado actualizado en tiempo real

---

## 🚀 Instalación y Configuración

### Requisitos Previos

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Puerto 8080 disponible

### Paso 1: Configurar Base de Datos

```bash
# Ejecutar scripts SQL en orden:
1. 03.BDD/Crea_BD.sql    # Crea la base de datos y tablas
2. 03.BDD/Carga_Datos.sql  # Carga datos iniciales
```

### Paso 2: Configurar Conexión

El archivo `application.yaml` ya está configurado con:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/eurekabank
    username: eureka
    password: admin
```

### Paso 3: Compilar y Ejecutar

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar la aplicación
mvn spring-boot:run
```

### Paso 4: Acceder a la Aplicación

- **Frontend**: http://localhost:8080/
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Health**: http://localhost:8080/api/health
- **WebSocket**: ws://localhost:8080/ws-eureka

---

## 🧪 Pruebas Unitarias

### Ejecutar Todas las Pruebas

```bash
mvn test
```

### Cobertura de Pruebas

#### AccountLockServiceTest
- ✅ Adquirir bloqueo exitosamente
- ✅ Rechazar bloqueo de cuenta ya bloqueada
- ✅ Liberar bloqueo correctamente
- ✅ Prevenir liberación por otro empleado
- ✅ Manejo de múltiples bloqueos concurrentes
- ✅ Bloqueos simultáneos en cuentas diferentes

#### TransaccionServiceTest
- ✅ Realizar depósito exitosamente
- ✅ Rechazar depósito con monto negativo
- ✅ Realizar retiro con saldo suficiente
- ✅ Rechazar retiro con saldo insuficiente
- ✅ Rechazar retiro con clave incorrecta
- ✅ Rechazar operación si cuenta bloqueada por otro cajero
- ✅ Lanzar excepción cuando cuenta no existe

---

## 🖥️ Interfaz de Usuario

### Características del Frontend

1. **Panel de Cuentas**
   - Lista de todas las cuentas activas
   - Indicador visual: 🟢 Verde (disponible) / 🔴 Rojo (bloqueada)
   - Búsqueda en tiempo real
   - Selección de cuenta para operar

2. **Panel de Operaciones**
   - Tabs para Depósito, Retiro y Transferencia
   - Formularios validados
   - Selección de cajero (empleado)
   - Bloqueo automático durante transacciones

3. **Panel de Historial**
   - Últimas transacciones de la cuenta seleccionada
   - Diferenciación visual: ingresos (verde) / salidas (rojo)
   - Información detallada de cada movimiento

4. **Notificaciones en Tiempo Real**
   - Alertas de bloqueo/desbloqueo
   - Confirmación de transacciones
   - Mensajes de error con descripción clara

---

## 📊 Estructura de la Base de Datos

### Tablas Principales

- **Cuenta**: Información de cuentas bancarias
- **Cliente**: Datos de clientes del banco
- **Movimiento**: Registro de todas las transacciones
- **TipoMovimiento**: Catálogo de tipos de operaciones
- **Empleado**: Información de cajeros/empleados
- **Moneda**: Tipos de moneda disponibles

### Relaciones

```
Cliente (1) ─── (N) Cuenta
Cuenta (1) ─── (N) Movimiento
Empleado (1) ─── (N) Movimiento
TipoMovimiento (1) ─── (N) Movimiento
Moneda (1) ─── (N) Cuenta
```

---

## 🔄 WebSocket - Comunicación en Tiempo Real

### Conexión

```javascript
const socket = new SockJS('http://localhost:8080/ws-eureka');
const stompClient = Stomp.over(socket);
```

### Suscripción al Topic

```javascript
stompClient.subscribe('/topic/cuentas', function(mensaje) {
    const notificacion = JSON.parse(mensaje.body);
    // tipo: 'BLOQUEO', 'DESBLOQUEO', 'ACTUALIZACION'
});
```

### Tipos de Notificaciones

1. **BLOQUEO**: Cuenta bloqueada por un cajero
2. **DESBLOQUEO**: Cuenta liberada
3. **ACTUALIZACION**: Saldo o datos de cuenta modificados

---

## 📝 Justificaciones del Proyecto

### 1. Metodología de Desarrollo

**Metodología Ágil (Scrum adaptado)**
- Desarrollo iterativo e incremental
- Historias de usuario para definir funcionalidades
- Sprints enfocados en funcionalidades completas
- Testing continuo durante el desarrollo

### 2. Arquitectura de Software (SOA - Service Oriented Architecture)

**Criterios de Calidad:**

- **Seguridad**: Validación de claves, control de acceso por empleado
- **Fiabilidad**: Transacciones ACID, manejo de excepciones
- **Usabilidad**: Interfaz intuitiva con feedback visual inmediato
- **Mantenibilidad**: Código modular, separación de responsabilidades
- **Escalabilidad**: Arquitectura preparada para múltiples instancias
- **Concurrencia**: Sistema thread-safe con bloqueos sincronizados

### 3. Patrones de Diseño

- **Repository**: Abstracción de acceso a datos
- **DTO**: Transferencia segura entre capas
- **Service Layer**: Lógica de negocio centralizada
- **Singleton**: Gestión centralizada de bloqueos
- **Observer**: Notificaciones en tiempo real vía WebSocket

### 4. Pruebas Unitarias

Las pruebas validan:
- **Integridad de datos**: No se permiten montos negativos
- **Concurrencia**: Solo un cajero puede operar una cuenta
- **Consistencia**: Saldos se actualizan correctamente
- **Seguridad**: Validación de claves y permisos

---

## 👥 Equipo de Desarrollo

**Grupo 04 - EurekaBank**

---

## 📄 Licencia

Este proyecto es parte de un caso de estudio académico.

---

## 📞 Soporte

Para dudas o problemas, revisar los logs en:
- Consola de Spring Boot
- Consola del navegador (F12)
- Verificar estado del servicio: http://localhost:8080/api/health

---

**¡Sistema EurekaBank listo para operar! 🚀**
