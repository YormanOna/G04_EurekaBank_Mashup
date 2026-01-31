package ec.edu.monster.service;

import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.OperacionCuentaResponse;
import ec.edu.monster.model.Cuenta;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EurekaWebClient {

    private static final String BASE_URL = "http://192.168.100.27:8085/api";
    private static final Client client = ClientBuilder.newClient();

    // ========= LOGIN =========
    public static String validarIngreso(String usuario, String password) {
        String url = BASE_URL + "/auth/login";
        
        // Construir JSON manualmente como String
        String jsonBody = "{\"user\":\"" + usuario + "\",\"password\":\"" + password + "\"}";
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            // Simple check: si el JSON contiene "success":true
            if (jsonResponse != null && jsonResponse.contains("\"success\":true")) {
                return "Exitoso";
            } else {
                return "Denegado";
            }
        } else {
            return "Error";
        }
    }

    // ========= CUENTAS =========
    public static List<Cuenta> obtenerTodasLasCuentas() {
        String url = BASE_URL + "/accounts";
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .get();

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            System.out.println("[WEBCLIENT DEBUG] JSON recibido del servidor:");
            System.out.println(jsonResponse);
            List<Cuenta> cuentas = parseCuentasList(jsonResponse);
            System.out.println("[WEBCLIENT DEBUG] Total cuentas parseadas: " + cuentas.size());
            for (Cuenta c : cuentas) {
                System.out.println("[WEBCLIENT DEBUG] Cuenta: " + c.getChr_cuencodigo() + " - Bloqueada: " + c.isBloqueada());
            }
            return cuentas;
        }
        return new ArrayList<>();
    }

    public static Cuenta obtenerCuentaPorId(String id) {
        String url = BASE_URL + "/accounts/" + id;
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .get();

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            return parseCuenta(jsonResponse);
        }
        return null;
    }

    // ========= MOVIMIENTOS/TRANSACCIONES =========
    public static List<Movimiento> traerMovimientos(String cuenta) {
        String url = BASE_URL + "/accounts/" + cuenta + "/transactions";
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .get();

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            System.out.println("[MOVIMIENTOS] Response JSON: " + jsonResponse);
            List<Movimiento> movs = parseMovimientosList(jsonResponse);
            System.out.println("[MOVIMIENTOS] Parsed " + movs.size() + " movimientos");
            for (Movimiento m : movs) {
                System.out.println("[MOVIMIENTOS] - Tipo: " + m.getTipo() + ", Acción: " + m.getAccion() + ", Importe: " + m.getImporte());
            }
            return movs;
        }
        return new ArrayList<>();
    }

    // ========= DEPÓSITO =========
    public static OperacionCuentaResponse regDeposito(String cuenta, double importe, String codigoEmpleado) {
        String url = BASE_URL + "/transactions/deposit";
        
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"monto\":" + importe + ",\"codigoEmpleado\":\"" + codigoEmpleado + "\"}";
        System.out.println("[DEPOSITO] URL: " + url);
        System.out.println("[DEPOSITO] Request: " + jsonBody);
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        System.out.println("[DEPOSITO] Status: " + response.getStatus());
        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            System.out.println("[DEPOSITO] Response: " + jsonResponse);
            OperacionCuentaResponse result = parseOperacionResponse(jsonResponse);
            System.out.println("[DEPOSITO] Parsed - Estado: " + result.getEstado() + ", Saldo: " + result.getSaldo());
            return result;
        } else {
            String errorBody = response.readEntity(String.class);
            System.out.println("[DEPOSITO] Error response: " + errorBody);
        }
        return null;
    }

    // ========= RETIRO =========
    public static OperacionCuentaResponse regRetiro(String cuenta, double importe, String codigoEmpleado) {
        String url = BASE_URL + "/transactions/withdraw";
        
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"monto\":" + importe + ",\"codigoEmpleado\":\"" + codigoEmpleado + "\"}";
        System.out.println("[RETIRO] URL: " + url);
        System.out.println("[RETIRO] Request: " + jsonBody);
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        System.out.println("[RETIRO] Status: " + response.getStatus());
        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            System.out.println("[RETIRO] Response: " + jsonResponse);
            OperacionCuentaResponse result = parseOperacionResponse(jsonResponse);
            System.out.println("[RETIRO] Parsed - Estado: " + result.getEstado() + ", Saldo: " + result.getSaldo());
            return result;
        } else {
            String errorBody = response.readEntity(String.class);
            System.out.println("[RETIRO] Error response: " + errorBody);
        }
        return null;
    }

    // ========= TRANSFERENCIA =========
    public static OperacionCuentaResponse regTransferencia(String cuentaOrigen, String cuentaDestino, double importe, String codigoEmpleado) {
        String url = BASE_URL + "/transactions/transfer";
        
        String jsonBody = "{\"codigoCuentaOrigen\":\"" + cuentaOrigen + "\",\"codigoCuentaDestino\":\"" + cuentaDestino + "\",\"monto\":" + importe + ",\"codigoEmpleado\":\"" + codigoEmpleado + "\"}";
        System.out.println("[TRANSFERENCIA] URL: " + url);
        System.out.println("[TRANSFERENCIA] Request: " + jsonBody);
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        System.out.println("[TRANSFERENCIA] Status: " + response.getStatus());
        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            System.out.println("[TRANSFERENCIA] Response: " + jsonResponse);
            OperacionCuentaResponse result = parseOperacionResponse(jsonResponse);
            System.out.println("[TRANSFERENCIA] Parsed - Estado: " + result.getEstado() + ", Saldo: " + result.getSaldo());
            return result;
        } else {
            String errorBody = response.readEntity(String.class);
            System.out.println("[TRANSFERENCIA] Error response: " + errorBody);
        }
        return null;
    }

    // ========= BLOQUEOS =========
    public static Map<String, Object> adquirirBloqueo(String cuenta, String empleado) {
        String url = BASE_URL + "/locks/acquire";
        
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"codigoEmpleado\":\"" + empleado + "\"}";
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            Map<String, Object> result = new HashMap<>();
            result.put("success", jsonResponse.contains("\"exito\":true"));
            return result;
        }
        return null;
    }

    public static Map<String, Object> liberarBloqueo(String cuenta, String empleado) {
        String url = BASE_URL + "/locks/release";
        
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"codigoEmpleado\":\"" + empleado + "\"}";
        
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(jsonBody, MediaType.APPLICATION_JSON));

        if (response.getStatus() == 200) {
            String jsonResponse = response.readEntity(String.class);
            Map<String, Object> result = new HashMap<>();
            result.put("success", jsonResponse.contains("\"exito\":true"));
            return result;
        }
        return null;
    }

    public static List<Map<String, Object>> obtenerBloqueosActivos() {
        String url = BASE_URL + "/locks/all";
        Response response = client.target(url)
                .request(MediaType.APPLICATION_JSON)
                .get();

        if (response.getStatus() == 200) {
            // Por ahora retornamos lista vacía, se puede implementar el parsing si es necesario
            return new ArrayList<>();
        }
        return new ArrayList<>();
    }
    
    // ========= UTILIDADES DE PARSING MANUAL =========
    
    private static List<Cuenta> parseCuentasList(String json) {
        List<Cuenta> cuentas = new ArrayList<>();
        if (json == null || json.trim().isEmpty() || json.trim().equals("[]")) {
            return cuentas;
        }
        
        // Usar un enfoque más simple y robusto
        String[] objects = json.split("\\},\\s*\\{");
        
        for (int i = 0; i < objects.length; i++) {
            String obj = objects[i].trim();
            
            // Limpiar corchetes y llaves
            obj = obj.replaceAll("^[\\[\\{]+", "").replaceAll("[\\}\\]]+$", "");
            
            Cuenta cuenta = parseCuentaFromFields(obj);
            if (cuenta != null && cuenta.getChr_cuencodigo() != null) {
                cuentas.add(cuenta);
            }
        }
        
        return cuentas;
    }
    
    private static Cuenta parseCuenta(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        // Limpiar llaves
        json = json.replaceAll("^[\\{]+", "").replaceAll("[\\}]+$", "");
        return parseCuentaFromFields(json);
    }
    
    private static Cuenta parseCuentaFromFields(String fields) {
        Cuenta cuenta = new Cuenta();
        
        // Dividir por comas que no están dentro de comillas
        String[] pairs = fields.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");
        
        for (String pair : pairs) {
            pair = pair.trim();
            
            // Buscar el patrón "clave":"valor"
            int colonIndex = pair.indexOf(":");
            if (colonIndex == -1) continue;
            
            String key = pair.substring(0, colonIndex).trim().replaceAll("\"", "");
            String value = pair.substring(colonIndex + 1).trim().replaceAll("^\"|\"$", "");
            
            switch (key) {
                case "codigo":
                    cuenta.setChr_cuencodigo(value);
                    break;
                case "codigoCliente":
                    cuenta.setVch_cliecodigo(value);
                    break;
                case "saldo":
                    try {
                        cuenta.setDec_cuensaldo(Double.parseDouble(value));
                    } catch (NumberFormatException e) {
                        cuenta.setDec_cuensaldo(0.0);
                    }
                    break;
                case "estado":
                    cuenta.setChr_cuenestado(value);
                    break;
                case "nombreCliente":
                    cuenta.setNombreCliente(value);
                    break;
                case "descripcionMoneda":
                    cuenta.setTipoMoneda(value);
                    break;
                case "codigoMoneda":
                    cuenta.setVch_monecodigo(value);
                    break;
                case "bloqueada":
                    cuenta.setBloqueada(Boolean.parseBoolean(value));
                    break;
                case "bloqueadaPor":
                    if (!value.equals("null")) {
                        cuenta.setBloqueadaPor(value);
                    }
                    break;
            }
        }
        
        // Solo retornar la cuenta si tiene al menos el código
        if (cuenta.getChr_cuencodigo() != null && !cuenta.getChr_cuencodigo().isEmpty()) {
            return cuenta;
        }
        
        return null;
    }
    
    private static List<Movimiento> parseMovimientosList(String json) {
        List<Movimiento> movimientos = new ArrayList<>();
        if (json == null || json.trim().equals("[]")) {
            return movimientos;
        }
        
        String[] items = json.split("\\},\\{");
        for (String item : items) {
            item = item.replace("[", "").replace("]", "").replace("{", "").replace("}", "");
            Movimiento mov = parseMovimientoFromFields(item);
            if (mov != null) {
                movimientos.add(mov);
            }
        }
        return movimientos;
    }
    
    private static Movimiento parseMovimientoFromFields(String fields) {
        Movimiento mov = new Movimiento();
        String[] pairs = fields.split(",(?=\\\"[^\\\"]*\\\":)");
        
        for (String pair : pairs) {
            if (pair.contains("\"numero\"")) {
                try {
                    mov.setNromov(Integer.parseInt(extractValue(pair)));
                } catch (NumberFormatException e) {
                    mov.setNromov(0);
                }
            } else if (pair.contains("\"fecha\"")) {
                mov.setFecha(extractValue(pair));
            } else if (pair.contains("\"descripcionTipo\"")) {
                mov.setTipo(extractValue(pair));
            } else if (pair.contains("\"tipoMovimiento\"") && mov.getTipo() == null) {
                mov.setTipo(extractValue(pair));
            } else if (pair.contains("\"accion\"")) {
                mov.setAccion(extractValue(pair));
            } else if (pair.contains("\"importe\"")) {
                try {
                    mov.setImporte(Double.parseDouble(extractValue(pair)));
                } catch (NumberFormatException e) {
                    mov.setImporte(0.0);
                }
            }
        }
        return mov;
    }
    
    private static OperacionCuentaResponse parseOperacionResponse(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        
        OperacionCuentaResponse response = new OperacionCuentaResponse();
        
        // TransaccionResponse del servidor tiene: exito (boolean), mensaje, movimiento, codigoTransaccion
        // OperacionCuentaResponse del cliente espera: estado (int), saldo (double)
        
        // Buscar el campo "exito"
        if (json.contains("\"exito\":true") || json.contains("\"exito\": true")) {
            response.setEstado(1); // Éxito
        } else {
            response.setEstado(0); // Error
        }
        
        // Buscar el saldo dentro del objeto movimiento -> saldoResultante
        int saldoIndex = json.indexOf("\"saldoResultante\"");
        if (saldoIndex != -1) {
            int colonIndex = json.indexOf(":", saldoIndex);
            if (colonIndex != -1) {
                int endIndex = colonIndex + 1;
                // Buscar el final del número (puede ser seguido por coma, llave o corchete)
                while (endIndex < json.length() && 
                       (Character.isDigit(json.charAt(endIndex)) || 
                        json.charAt(endIndex) == '.' || 
                        json.charAt(endIndex) == '-')) {
                    endIndex++;
                }
                try {
                    String saldoStr = json.substring(colonIndex + 1, endIndex).trim();
                    response.setSaldo(Double.parseDouble(saldoStr));
                } catch (Exception e) {
                    response.setSaldo(0.0);
                }
            }
        }
        
        return response;
    }
    
    private static String extractValue(String pair) {
        int colonIndex = pair.indexOf(":");
        if (colonIndex == -1) {
            return "";
        }
        String value = pair.substring(colonIndex + 1).trim();
        // Remover comillas si existen
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }
}
