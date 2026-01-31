package ec.edu.monster.controller;

import ec.edu.monster.service.EurekaWebClient;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "MenuController", urlPatterns = {"/menu"})
public class MenuController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        String usuario = (String) session.getAttribute("usuario");
        
        // Obtener todas las cuentas activas (usando la nueva API)
        List<Cuenta> cuentas = EurekaWebClient.obtenerTodasLasCuentas();
        request.setAttribute("cuentas", cuentas);
        
        // Si se selecciona una cuenta, cargar sus movimientos
        String cuentaSeleccionada = request.getParameter("cuenta");
        if (cuentaSeleccionada != null && !cuentaSeleccionada.isEmpty()) {
            List<Movimiento> movimientos = EurekaWebClient.traerMovimientos(cuentaSeleccionada);
            request.setAttribute("movimientos", movimientos);
            request.setAttribute("cuentaSeleccionada", cuentaSeleccionada);
        }

        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/menu.jsp");
        rd.forward(request, response);
    }
}
