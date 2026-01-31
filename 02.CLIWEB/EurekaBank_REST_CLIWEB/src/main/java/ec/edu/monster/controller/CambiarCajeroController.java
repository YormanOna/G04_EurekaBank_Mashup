package ec.edu.monster.controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "CambiarCajeroController", urlPatterns = {"/cambiarCajero"})
public class CambiarCajeroController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        PrintWriter out = response.getWriter();
        
        if (session == null || session.getAttribute("usuario") == null) {
            out.print("{\"success\":false,\"message\":\"No hay sesión activa\"}");
            return;
        }

        String codigoEmpleado = request.getParameter("codigoEmpleado");
        
        if (codigoEmpleado != null && !codigoEmpleado.isEmpty()) {
            session.setAttribute("codigoEmpleado", codigoEmpleado);
            out.print("{\"success\":true,\"codigoEmpleado\":\"" + codigoEmpleado + "\"}");
        } else {
            out.print("{\"success\":false,\"message\":\"Código de empleado no válido\"}");
        }
        
        out.flush();
    }
}
