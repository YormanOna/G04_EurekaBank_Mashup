package ec.edu.monster.controller;

import ec.edu.monster.service.EurekaWebClient;
import ec.edu.monster.model.OperacionCuentaResponse;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "OperacionController", urlPatterns = {"/operacion"})
public class OperacionController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        String usuario = (String) session.getAttribute("usuario");
        String codigoEmpleado = (String) session.getAttribute("codigoEmpleado");
        // Si no hay código de empleado en la sesión, usar el empleado de Internet por defecto
        if (codigoEmpleado == null || codigoEmpleado.isEmpty()) {
            codigoEmpleado = "9999";
        }
        String action = request.getParameter("action");
        String mensaje = null;
        Double saldo = null;
        String cuentaAfectada = null;

        try {
            switch (action) {
                case "deposito": {
                    String cuenta = request.getParameter("cuenta");
                    double importe = Double.parseDouble(request.getParameter("importe"));

                    // El servidor maneja el bloqueo automáticamente
                    OperacionCuentaResponse res = EurekaWebClient.regDeposito(cuenta, importe, codigoEmpleado);
                    if (res != null && res.getEstado() == 1) {
                        mensaje = "Depósito realizado correctamente por $" + String.format("%.2f", importe) + ".";
                        saldo = res.getSaldo();
                        cuentaAfectada = cuenta;
                    } else {
                        mensaje = "Error al realizar el depósito.";
                    }
                    break;
                }
                
                case "retiro": {
                    String cuenta = request.getParameter("cuenta");
                    double importe = Double.parseDouble(request.getParameter("importe"));

                    // El servidor maneja el bloqueo automáticamente
                    OperacionCuentaResponse res = EurekaWebClient.regRetiro(cuenta, importe, codigoEmpleado);
                    if (res != null && res.getEstado() == 1) {
                        mensaje = "Retiro realizado correctamente por $" + String.format("%.2f", importe) + ".";
                        saldo = res.getSaldo();
                        cuentaAfectada = cuenta;
                    } else {
                        mensaje = "Error al realizar el retiro. Verifique que tenga saldo suficiente.";
                    }
                    break;
                }
                
                case "transferencia": {
                    String cuentaOrigen = request.getParameter("cuentaOrigen");
                    String cuentaDestino = request.getParameter("cuentaDestino");
                    double importe = Double.parseDouble(request.getParameter("importe"));

                    // El servidor maneja el bloqueo automáticamente
                    OperacionCuentaResponse res = EurekaWebClient.regTransferencia(cuentaOrigen, cuentaDestino, importe, codigoEmpleado);
                    if (res != null && res.getEstado() == 1) {
                        mensaje = "Transferencia de $" + String.format("%.2f", importe)
                                + " desde la cuenta " + cuentaOrigen
                                + " hacia la cuenta " + cuentaDestino + " realizada correctamente.";
                        saldo = res.getSaldo();
                        cuentaAfectada = cuentaOrigen;
                    } else {
                        mensaje = "Error al realizar la transferencia. Verifique saldo y cuentas.";
                    }
                    break;
                }
                
                default:
                    mensaje = "Operación no reconocida.";
            }
        } catch (NumberFormatException ex) {
            mensaje = "Error: Monto inválido. Por favor ingrese un número válido.";
        } catch (Exception ex) {
            mensaje = "Error en la operación: " + ex.getMessage();
            ex.printStackTrace();
        }

        request.setAttribute("mensaje", mensaje);
        if (saldo != null) {
            request.setAttribute("saldo", saldo);
        }
        if (cuentaAfectada != null) {
            request.setAttribute("cuenta", cuentaAfectada);
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/mensaje.jsp");
        rd.forward(request, response);
    }
}
