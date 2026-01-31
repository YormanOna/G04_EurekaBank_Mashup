package ec.edu.monster.service;

import com.google.gson.*;
import ec.edu.monster.config.AppConfig;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.OperacionCuentaResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente REST actualizado para la nueva API (puerto 8085)
 */
public class RestEurekaApiModerno {

    private static final String BASE_URL = "http://192.168.100.27:8085/api";
    
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final Gson gson = new GsonBuilder()
            .setLenient()
            .create();

    private HttpResponse<String> send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) return res;
        throw new IOException(req.uri() + " -> " + res.statusCode() + " | " + res.body());
    }

    // Login
    public boolean validarIngreso(String usuario, String password) throws Exception {
        String uri = BASE_URL + "/auth/login";
        
        String jsonBody = String.format("{\"user\":\"%s\",\"password\":\"%s\"}", usuario, password);
        System.out.println("[LOGIN] Request: " + jsonBody);
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        String responseBody = send(req).body();
        System.out.println("[LOGIN] Response: " + responseBody);
        
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        boolean success = json.has("success") && json.get("success").getAsBoolean();
        System.out.println("[LOGIN] Success: " + success);
        
        return success;
    }

    // Obtener todas las cuentas
    public List<Cuenta> obtenerCuentas() throws Exception {
        String uri = BASE_URL + "/accounts";
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        String body = send(req).body();
        JsonArray arr = JsonParser.parseString(body).getAsJsonArray();
        
        List<Cuenta> cuentas = new ArrayList<>();
        for (JsonElement elem : arr) {
            JsonObject obj = elem.getAsJsonObject();
            Cuenta cuenta = new Cuenta();
            cuenta.setCodigo(getStringOrDefault(obj, "codigo", ""));
            cuenta.setTitular(getStringOrDefault(obj, "nombreCliente", ""));
            cuenta.setSaldo(getDoubleOrDefault(obj, "saldo", 0.0));
            cuenta.setMoneda(getStringOrDefault(obj, "descripcionMoneda", ""));
            cuenta.setEstado(getStringOrDefault(obj, "estado", ""));
            
            // Capturar estado de bloqueo
            cuenta.setBloqueada(getBooleanOrDefault(obj, "bloqueada", false));
            if (obj.has("bloqueadaPor") && !obj.get("bloqueadaPor").isJsonNull()) {
                cuenta.setBloqueadaPor(obj.get("bloqueadaPor").getAsString());
            }
            
            cuentas.add(cuenta);
        }
        
        return cuentas;
    }

    // Obtener movimientos de una cuenta
    public List<Movimiento> traerMovimientos(String cuenta) throws Exception {
        String uri = BASE_URL + "/accounts/" + cuenta + "/transactions";
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        String body = send(req).body();
        JsonArray arr = JsonParser.parseString(body).getAsJsonArray();
        
        List<Movimiento> movimientos = new ArrayList<>();
        for (JsonElement elem : arr) {
            JsonObject obj = elem.getAsJsonObject();
            Movimiento mov = new Movimiento();
            mov.setCuenta(getStringOrDefault(obj, "codigoCuenta", ""));
            mov.setNromov(getIntOrDefault(obj, "numero", 0));
            mov.setFecha(getStringOrDefault(obj, "fecha", ""));
            mov.setTipo(getStringOrDefault(obj, "descripcionTipo", ""));
            mov.setAccion(getStringOrDefault(obj, "accion", ""));
            mov.setImporte(getDoubleOrDefault(obj, "importe", 0.0));
            movimientos.add(mov);
        }
        
        return movimientos;
    }

    // Depósito
    public OperacionCuentaResponse realizarDeposito(String cuenta, double monto, String empleado) throws Exception {
        String uri = BASE_URL + "/transactions/deposit";
        
        // NO usar comillas en el monto (es un número, no string)
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"monto\":" + monto + ",\"codigoEmpleado\":\"" + empleado + "\"}";
        System.out.println("[DEPOSITO] Request: " + jsonBody);
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        String body = send(req).body();
        System.out.println("[DEPOSITO] Response: " + body);
        return parsearRespuestaOperacion(body);
    }

    // Retiro
    public OperacionCuentaResponse realizarRetiro(String cuenta, double monto, String empleado) throws Exception {
        String uri = BASE_URL + "/transactions/withdraw";
        
        String jsonBody = "{\"codigoCuenta\":\"" + cuenta + "\",\"monto\":" + monto + ",\"codigoEmpleado\":\"" + empleado + "\"}";
        System.out.println("[RETIRO] Request: " + jsonBody);
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        String body = send(req).body();
        System.out.println("[RETIRO] Response: " + body);
        return parsearRespuestaOperacion(body);
    }

    // Transferencia
    public OperacionCuentaResponse realizarTransferencia(String origen, String destino, double monto, String empleado) throws Exception {
        String uri = BASE_URL + "/transactions/transfer";
        
        String jsonBody = "{\"codigoCuentaOrigen\":\"" + origen + "\",\"codigoCuentaDestino\":\"" + destino + "\",\"monto\":" + monto + ",\"codigoEmpleado\":\"" + empleado + "\"}";
        System.out.println("[TRANSFERENCIA] Request: " + jsonBody);
        
        HttpRequest req = HttpRequest.newBuilder(URI.create(uri))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        String body = send(req).body();
        System.out.println("[TRANSFERENCIA] Response: " + body);
        return parsearRespuestaOperacion(body);
    }

    private OperacionCuentaResponse parsearRespuestaOperacion(String body) {
        JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
        
        OperacionCuentaResponse response = new OperacionCuentaResponse();
        
        // Verificar éxito
        boolean exito = obj.has("exito") && obj.get("exito").getAsBoolean();
        response.setEstado(exito ? 1 : 0);
        
        // Extraer saldo del movimiento
        if (obj.has("movimiento") && !obj.get("movimiento").isJsonNull()) {
            JsonObject movimiento = obj.getAsJsonObject("movimiento");
            double saldo = getDoubleOrDefault(movimiento, "saldoResultante", 0.0);
            response.setSaldo(saldo);
        }
        
        return response;
    }

    // Utilidades
    private String getStringOrDefault(JsonObject obj, String key, String defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return defaultValue;
    }

    private double getDoubleOrDefault(JsonObject obj, String key, double defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsDouble();
        }
        return defaultValue;
    }

    private int getIntOrDefault(JsonObject obj, String key, int defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsInt();
        }
        return defaultValue;
    }
    
    private boolean getBooleanOrDefault(JsonObject obj, String key, boolean defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsBoolean();
        }
        return defaultValue;
    }
}
