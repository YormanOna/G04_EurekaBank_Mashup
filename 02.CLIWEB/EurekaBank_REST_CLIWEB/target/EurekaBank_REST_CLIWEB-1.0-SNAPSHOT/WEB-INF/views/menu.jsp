<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="ec.edu.monster.model.Cuenta"%>
<%@page import="ec.edu.monster.model.Movimiento"%>
<%
    String usuario = (String) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }
    @SuppressWarnings("unchecked")
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    @SuppressWarnings("unchecked")
    List<Movimiento> movimientos = (List<Movimiento>) request.getAttribute("movimientos");
    String cuentaSeleccionada = (String) request.getAttribute("cuentaSeleccionada");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>EurekaBank - Sistema de Cajeros Automáticos</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <!-- SockJS y STOMP para WebSocket -->
    <script src="https://cdnjs.cloudflare.com/ajax/libs/sockjs-client/1.6.1/sockjs.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/stomp.js/2.3.3/stomp.min.js"></script>
    
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        :root {
            --indigo: #667eea;
            --purple: #764ba2;
            --verde: #10b981;
            --rojo: #ef4444;
            --morado: #764ba2;
            --amarillo: #f59e0b;
            --azul: #3b82f6;
        }

        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
            background: linear-gradient(135deg, var(--indigo) 0%, var(--purple) 100%);
            min-height: 100vh;
            color: #1f2937;
        }

        /* ========== 1. HEADER ========== */
        .header {
            background: white;
            padding: 15px 30px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .header-left {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .bank-logo {
            width: 45px;
            height: 45px;
            background: linear-gradient(135deg, var(--indigo), var(--purple));
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 22px;
        }

        .bank-info h1 {
            font-size: 20px;
            color: #111827;
            font-weight: 700;
        }

        .bank-info small {
            font-size: 12px;
            color: #6b7280;
        }

        .header-right {
            display: flex;
            align-items: center;
            gap: 20px;
        }

        .cajero-dropdown {
            position: relative;
        }

        .cajero-dropdown select {
            padding: 8px 40px 8px 35px;
            border: 2px solid #e5e7eb;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
            appearance: none;
            background: white;
            color: #374151;
        }

        .cajero-dropdown i.fa-user {
            position: absolute;
            left: 12px;
            top: 50%;
            transform: translateY(-50%);
            color: #6b7280;
            pointer-events: none;
        }

        .cajero-dropdown i.fa-chevron-down {
            position: absolute;
            right: 12px;
            top: 50%;
            transform: translateY(-50%);
            color: #6b7280;
            pointer-events: none;
            font-size: 12px;
        }

        .ws-indicator {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 8px 16px;
            border-radius: 20px;
            font-size: 13px;
            font-weight: 600;
        }

        .ws-indicator.conectado {
            background: #d1fae5;
            color: #065f46;
        }

        .ws-indicator.desconectado {
            background: #fee2e2;
            color: #991b1b;
        }

        .ws-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            animation: pulse 2s infinite;
        }

        .ws-indicator.conectado .ws-dot {
            background: var(--verde);
        }

        .ws-indicator.desconectado .ws-dot {
            background: var(--rojo);
        }

        @keyframes pulse {
            0%, 100% { opacity: 1; transform: scale(1); }
            50% { opacity: 0.6; transform: scale(0.95); }
        }

        /* ========== 2. BANNER CUENTA SELECCIONADA ========== */
        .cuenta-selected-banner {
            background: linear-gradient(135deg, var(--indigo), var(--purple));
            padding: 25px 30px;
            color: white;
            display: none;
        }

        .cuenta-selected-banner.show {
            display: block;
        }

        .banner-content {
            max-width: 1400px;
            margin: 0 auto;
            display: grid;
            grid-template-columns: 1fr auto;
            gap: 30px;
            align-items: center;
        }

        .banner-info h3 {
            font-size: 14px;
            opacity: 0.9;
            margin-bottom: 8px;
            font-weight: 500;
        }

        .banner-codigo {
            font-size: 32px;
            font-weight: 700;
            font-family: 'Courier New', monospace;
            margin-bottom: 5px;
            letter-spacing: 2px;
        }

        .banner-titular {
            font-size: 16px;
            opacity: 0.95;
        }

        .banner-saldo {
            text-align: right;
        }

        .banner-saldo-label {
            font-size: 13px;
            opacity: 0.9;
            margin-bottom: 5px;
        }

        .banner-saldo-amount {
            font-size: 40px;
            font-weight: 700;
            margin-bottom: 3px;
        }

        .banner-saldo-currency {
            font-size: 13px;
            opacity: 0.9;
        }

        /* ========== 3. LAYOUT PRINCIPAL ========== */
        .main-layout {
            max-width: 1400px;
            margin: 25px auto;
            padding: 0 25px;
            display: grid;
            grid-template-columns: 350px 1fr;
            grid-template-rows: auto auto;
            gap: 20px;
        }

        /* ========== 4. PANEL CUENTAS (Izquierda) ========== */
        .cuentas-panel {
            grid-row: 1 / 3;
            background: white;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
            height: fit-content;
            max-height: calc(100vh - 200px);
            display: flex;
            flex-direction: column;
        }

        .cuentas-header h3 {
            font-size: 16px;
            font-weight: 700;
            color: #111827;
            margin-bottom: 15px;
        }

        .search-cuentas {
            position: relative;
            margin-bottom: 15px;
        }

        .search-cuentas input {
            width: 100%;
            padding: 10px 15px 10px 40px;
            border: 2px solid #e5e7eb;
            border-radius: 8px;
            font-size: 14px;
            outline: none;
            transition: border-color 0.2s;
        }

        .search-cuentas input:focus {
            border-color: var(--indigo);
        }

        .search-cuentas i {
            position: absolute;
            left: 13px;
            top: 50%;
            transform: translateY(-50%);
            color: #9ca3af;
            font-size: 14px;
        }

        .cuentas-list {
            overflow-y: auto;
            flex: 1;
        }

        .cuentas-list::-webkit-scrollbar {
            width: 5px;
        }

        .cuentas-list::-webkit-scrollbar-thumb {
            background: #d1d5db;
            border-radius: 10px;
        }

        .cuenta-item {
            padding: 14px;
            margin-bottom: 10px;
            border-radius: 10px;
            cursor: pointer;
            transition: all 0.2s;
            border: 2px solid transparent;
            background: white; /* Fondo por defecto */
        }

        .cuenta-item.disponible {
            background: linear-gradient(135deg, #d1fae5, #ecfdf5) !important;
        }

        .cuenta-item.bloqueada {
            background: linear-gradient(135deg, #fca5a5, #fecaca) !important;
            cursor: not-allowed !important;
            border-color: #ef4444 !important;
        }

        .cuenta-item.selected {
            border-color: var(--indigo);
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }

        .cuenta-item:hover:not(.bloqueada) {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0,0,0,0.08);
        }

        .cuenta-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;
        }

        .cuenta-codigo {
            font-size: 15px;
            font-weight: 700;
            font-family: 'Courier New', monospace;
            color: #111827;
        }

        .cuenta-status-badge {
            padding: 3px 10px;
            border-radius: 12px;
            font-size: 11px;
            font-weight: 600;
            display: flex;
            align-items: center;
            gap: 4px;
        }

        .cuenta-status-badge.disponible {
            background: var(--verde);
            color: white;
        }

        .cuenta-status-badge.bloqueada {
            background: var(--rojo);
            color: white;
        }

        .cuenta-titular {
            font-size: 13px;
            color: #6b7280;
            margin-bottom: 8px;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .cuenta-saldo {
            font-size: 19px;
            font-weight: 700;
            color: var(--verde);
        }

        .cuenta-bloqueador-info {
            margin-top: 5px;
            font-size: 11px;
            color: #991b1b;
            display: flex;
            align-items: center;
            gap: 4px;
        }

        /* ========== 5. PANEL OPERACIONES (Centro Superior) ========== */
        .operaciones-panel {
            background: white;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
            min-height: 420px;
        }

        .operaciones-panel h3 {
            font-size: 16px;
            font-weight: 700;
            color: #111827;
            margin-bottom: 15px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .operaciones-tabs {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
            border-bottom: 2px solid #f3f4f6;
        }

        .op-tab {
            padding: 10px 18px;
            background: transparent;
            border: none;
            border-bottom: 3px solid transparent;
            cursor: pointer;
            font-size: 14px;
            font-weight: 600;
            color: #6b7280;
            transition: all 0.2s;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .op-tab:hover {
            color: var(--indigo);
        }

        .op-tab.active.deposito {
            color: var(--verde);
            border-bottom-color: var(--verde);
        }

        .op-tab.active.retiro {
            color: var(--rojo);
            border-bottom-color: var(--rojo);
        }

        .op-tab.active.transferencia {
            color: var(--morado);
            border-bottom-color: var(--morado);
        }

        .op-content {
            display: none;
        }

        .op-content.active {
            display: block;
        }

        .form-field {
            margin-bottom: 16px;
        }

        .form-field label {
            display: block;
            font-size: 14px;
            font-weight: 600;
            color: #374151;
            margin-bottom: 6px;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .form-field input,
        .form-field select {
            width: 100%;
            padding: 11px 14px;
            border: 2px solid #e5e7eb;
            border-radius: 8px;
            font-size: 14px;
            outline: none;
            transition: border-color 0.2s;
        }

        .form-field input:focus,
        .form-field select:focus {
            border-color: var(--indigo);
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }

        .btn-realizar {
            width: 100%;
            padding: 13px;
            border: none;
            border-radius: 8px;
            font-size: 15px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.2s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            color: white;
        }

        .btn-realizar.deposito {
            background: linear-gradient(135deg, var(--verde), #059669);
        }

        .btn-realizar.retiro {
            background: linear-gradient(135deg, var(--rojo), #dc2626);
        }

        .btn-realizar.transferencia {
            background: linear-gradient(135deg, var(--morado), #6d28d9);
        }

        .btn-realizar:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        }

        .btn-realizar:active {
            transform: translateY(0);
        }

        /* ========== 6. PANEL HISTORIAL (Centro Inferior) ========== */
        .historial-panel {
            background: white;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        .historial-panel h3 {
            font-size: 16px;
            font-weight: 700;
            color: #111827;
            margin-bottom: 15px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .historial-container {
            max-height: 350px;
            overflow-y: auto;
        }

        .historial-container::-webkit-scrollbar {
            width: 5px;
        }

        .historial-container::-webkit-scrollbar-thumb {
            background: #d1d5db;
            border-radius: 10px;
        }

        .historial-empty {
            text-align: center;
            padding: 50px 20px;
            color: #9ca3af;
        }

        .historial-empty i {
            font-size: 50px;
            margin-bottom: 12px;
            opacity: 0.4;
        }

        .transaccion-item {
            padding: 14px;
            margin-bottom: 8px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            gap: 12px;
            transition: all 0.2s;
        }

        .transaccion-item:hover {
            transform: translateX(4px);
        }

        .transaccion-item.ingreso {
            background: linear-gradient(135deg, #d1fae5, #ecfdf5);
            border-left: 4px solid var(--verde);
        }

        .transaccion-item.salida {
            background: linear-gradient(135deg, #fee2e2, #fef2f2);
            border-left: 4px solid var(--rojo);
        }

        .transaccion-icono {
            width: 38px;
            height: 38px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 18px;
            font-weight: 700;
            flex-shrink: 0;
        }

        .transaccion-item.ingreso .transaccion-icono {
            background: var(--verde);
            color: white;
        }

        .transaccion-item.salida .transaccion-icono {
            background: var(--rojo);
            color: white;
        }

        .transaccion-detalles {
            flex: 1;
        }

        .transaccion-tipo {
            font-size: 14px;
            font-weight: 600;
            color: #111827;
            margin-bottom: 3px;
        }

        .transaccion-fecha {
            font-size: 12px;
            color: #9ca3af;
            display: flex;
            align-items: center;
            gap: 5px;
        }

        .transaccion-monto {
            font-size: 17px;
            font-weight: 700;
            text-align: right;
        }

        .transaccion-item.ingreso .transaccion-monto {
            color: var(--verde);
        }

        .transaccion-item.salida .transaccion-monto {
            color: var(--rojo);
        }

        .transaccion-ref {
            font-size: 11px;
            color: #9ca3af;
        }

        /* ========== 7. SISTEMA DE NOTIFICACIONES TOAST ========== */
        .toast-area {
            position: fixed;
            bottom: 20px;
            right: 20px;
            z-index: 9999;
            display: flex;
            flex-direction: column;
            gap: 10px;
            max-width: 350px;
        }

        .toast {
            min-width: 300px;
            padding: 16px 20px;
            border-radius: 10px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.2);
            display: flex;
            align-items: start;
            gap: 12px;
            color: white;
            animation: toastSlideIn 0.3s ease;
            position: relative;
        }

        @keyframes toastSlideIn {
            from {
                transform: translateX(400px);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }

        .toast.success {
            background: linear-gradient(135deg, var(--verde), #059669);
        }

        .toast.error {
            background: linear-gradient(135deg, var(--rojo), #dc2626);
        }

        .toast.warning {
            background: linear-gradient(135deg, var(--amarillo), #d97706);
        }

        .toast.info {
            background: linear-gradient(135deg, var(--azul), #2563eb);
        }

        .toast-icono {
            font-size: 22px;
            flex-shrink: 0;
        }

        .toast-body {
            flex: 1;
        }

        .toast-title {
            font-size: 15px;
            font-weight: 700;
            margin-bottom: 3px;
        }

        .toast-mensaje {
            font-size: 13px;
            opacity: 0.95;
            line-height: 1.4;
        }

        .toast-cerrar {
            cursor: pointer;
            font-size: 16px;
            opacity: 0.8;
            transition: opacity 0.2s;
            flex-shrink: 0;
        }

        .toast-cerrar:hover {
            opacity: 1;
        }
        
        /* ========== 8. OVERLAY DE CARGA ========== */
        .loading-overlay {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0, 0, 0, 0.7);
            display: none;
            justify-content: center;
            align-items: center;
            z-index: 10000;
        }
        
        .loading-overlay.active {
            display: flex;
        }
        
        .loading-spinner {
            background: white;
            padding: 40px 50px;
            border-radius: 15px;
            text-align: center;
            box-shadow: 0 10px 40px rgba(0,0,0,0.3);
        }
        
        .spinner {
            width: 60px;
            height: 60px;
            margin: 0 auto 20px;
            border: 5px solid #f3f4f6;
            border-top: 5px solid var(--indigo);
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }
        
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        
        .loading-text {
            font-size: 16px;
            font-weight: 600;
            color: #374151;
            margin: 0;
        }
        
        .loading-subtext {
            font-size: 13px;
            color: #6b7280;
            margin-top: 8px;
        }

        /* ========== RESPONSIVE ========== */
        @media (max-width: 1100px) {
            .main-layout {
                grid-template-columns: 1fr;
                grid-template-rows: auto auto auto;
            }

            .cuentas-panel {
                grid-row: auto;
                max-height: 450px;
            }
        }

        @media (max-width: 768px) {
            .header {
                flex-direction: column;
                gap: 12px;
                padding: 12px 20px;
            }

            .header-right {
                width: 100%;
                justify-content: space-between;
            }

            .banner-content {
                grid-template-columns: 1fr;
                gap: 15px;
                text-align: center;
            }

            .banner-saldo {
                text-align: center;
            }

            .main-layout {
                padding: 0 15px;
            }

            .toast-area {
                right: 10px;
                left: 10px;
                max-width: none;
            }

            .toast {
                min-width: auto;
            }
        }
    </style>
</head>
<body>

    <!-- ========== 1. HEADER ========== -->
    <header class="header">
        <div class="header-left">
            <div class="bank-logo">
                <i class="fas fa-university"></i>
            </div>
            <div class="bank-info">
                <h1>EurekaBank</h1>
                <small>Sistema de Cajeros Automáticos</small>
            </div>
        </div>
        <div class="header-right">
            <div class="cajero-dropdown">
                <i class="fas fa-user"></i>
                <select id="cajeroSelect" onchange="cambiarCajero(this.value)">
                    <option value="0001">Cajero 1 (EMP0001)</option>
                    <option value="0002">Cajero 2 (EMP0002)</option>
                    <option value="0003">Cajero 3 (EMP0003)</option>
                    <option value="0004">Cajero 4 (EMP0004)</option>
                </select>
                <i class="fas fa-chevron-down"></i>
            </div>
            <div class="ws-indicator desconectado" id="wsIndicator">
                <div class="ws-dot"></div>
                <span id="wsText">Desconectado</span>
            </div>
        </div>
    </header>

    <!-- ========== 2. BANNER CUENTA SELECCIONADA ========== -->
    <div class="cuenta-selected-banner <%= cuentaSeleccionada != null ? "show" : "" %>" id="selectedBanner">
        <div class="banner-content">
            <div class="banner-info">
                <h3>Cuenta Seleccionada</h3>
                <div class="banner-codigo" id="bannerCodigo">
                    <%= cuentaSeleccionada != null ? cuentaSeleccionada : "00000000" %>
                </div>
                <div class="banner-titular" id="bannerTitular">
                    <%
                    if (cuentaSeleccionada != null && cuentas != null) {
                        for (Cuenta c : cuentas) {
                            if (c.getChr_cuencodigo().equals(cuentaSeleccionada)) {
                                out.print(c.getNombreCliente() != null ? c.getNombreCliente() : c.getVch_cliecodigo());
                                break;
                            }
                        }
                    }
                    %>
                </div>
            </div>
            <div class="banner-saldo">
                <div class="banner-saldo-label">Saldo Disponible</div>
                <div class="banner-saldo-amount" id="bannerSaldo">
                    $ <%
                    if (cuentaSeleccionada != null && cuentas != null) {
                        for (Cuenta c : cuentas) {
                            if (c.getChr_cuencodigo().equals(cuentaSeleccionada)) {
                                out.print(String.format("%.2f", c.getDec_cuensaldo()));
                                break;
                            }
                        }
                    }
                    %>
                </div>
                <div class="banner-saldo-currency">Dólares Americanos (USD)</div>
            </div>
        </div>
    </div>

    <!-- ========== LAYOUT PRINCIPAL ========== -->
    <main class="main-layout">
        
        <!-- ========== 3. PANEL IZQUIERDO - CUENTAS ========== -->
        <aside class="cuentas-panel">
            <div class="cuentas-header">
                <h3>Cuentas Activas</h3>
                <div class="search-cuentas">
                    <i class="fas fa-search"></i>
                    <input type="text" id="searchInput" placeholder="Buscar por código o titular..." onkeyup="buscarCuentas()">
                </div>
            </div>
            <div class="cuentas-list" id="cuentasList">
                <%
                if (cuentas != null && !cuentas.isEmpty()) {
                    for (Cuenta cta : cuentas) {
                        // Validaci\u00f3n null-safe
                        if (cta == null || cta.getChr_cuencodigo() == null) continue;
                        
                        String codigoCuenta = cta.getChr_cuencodigo();
                        String selected = (cuentaSeleccionada != null && cuentaSeleccionada.equals(codigoCuenta)) ? "selected" : "";
                        String estado = cta.isBloqueada() ? "bloqueada" : "disponible";
                        String nombreCliente = cta.getNombreCliente() != null ? cta.getNombreCliente() : 
                                              (cta.getVch_cliecodigo() != null ? cta.getVch_cliecodigo() : "Cliente");
                        
                        // Debug: imprimir el estado en consola del servidor
                        System.out.println("[JSP DEBUG] Cuenta: " + codigoCuenta + " - Bloqueada: " + cta.isBloqueada() + " - Estado clase: " + estado);
                %>
                <!-- Cuenta <%= codigoCuenta %> - Bloqueada: <%= cta.isBloqueada() %> - Clase: <%= estado %> -->
                <div class="cuenta-item <%= estado %> <%= selected %>" 
                     onclick="seleccionarCuenta('<%= codigoCuenta %>')"
                     data-codigo="<%= codigoCuenta %>"
                     data-titular="<%= nombreCliente %>">
                    <div class="cuenta-header">
                        <div class="cuenta-codigo"><%= codigoCuenta %></div>
                        <div class="cuenta-status-badge <%= estado %>">
                            <i class="fas <%= estado.equals("disponible") ? "fa-check" : "fa-lock" %>"></i>
                            <%= estado.equals("disponible") ? "Disponible" : "Bloqueada" %>
                        </div>
                    </div>
                    <div class="cuenta-titular">
                        <i class="fas fa-user"></i>
                        <%= nombreCliente %>
                    </div>
                    <div class="cuenta-saldo">$ <%= String.format("%.2f", cta.getDec_cuensaldo()) %></div>
                </div>
                <%
                    }
                } else {
                %>
                <div style="text-align: center; padding: 40px 20px; color: #9ca3af;">
                    <i class="fas fa-inbox" style="font-size: 48px; margin-bottom: 12px; opacity: 0.3;"></i>
                    <p>No hay cuentas disponibles</p>
                </div>
                <%
                }
                %>
            </div>
        </aside>

        <!-- ========== 4. PANEL CENTRAL - OPERACIONES ========== -->
        <section class="operaciones-panel">
            <h3>Operaciones Bancarias</h3>

            <div class="operaciones-tabs">
                <button class="op-tab deposito active" onclick="cambiarTab('deposito')">
                    <i class="fas fa-arrow-down"></i>
                    Depósito
                </button>
                <button class="op-tab retiro" onclick="cambiarTab('retiro')">
                    <i class="fas fa-arrow-up"></i>
                    Retiro
                </button>
                <button class="op-tab transferencia" onclick="cambiarTab('transferencia')">
                    <i class="fas fa-exchange-alt"></i>
                    Transferencia
                </button>
            </div>

            <!-- Tab 1: Depósito -->
            <div class="op-content active" id="deposito">
                <form action="<%= request.getContextPath() %>/operacion" method="post">
                    <input type="hidden" name="action" value="deposito">
                    
                    <div class="form-field">
                        <label><i class="fas fa-credit-card"></i> Cuenta</label>
                        <select name="cuenta" required>
                            <option value="">Seleccione una cuenta</option>
                            <%
                            if (cuentas != null) {
                                for (Cuenta c : cuentas) {
                                    String sel = (cuentaSeleccionada != null && cuentaSeleccionada.equals(c.getChr_cuencodigo())) ? "selected" : "";
                            %>
                            <option value="<%= c.getChr_cuencodigo() %>" <%= sel %>>
                                <%= c.getChr_cuencodigo() %> - <%= c.getNombreCliente() != null ? c.getNombreCliente() : c.getVch_cliecodigo() %>
                            </option>
                            <%
                                }
                            }
                            %>
                        </select>
                    </div>

                    <div class="form-field">
                        <label><i class="fas fa-dollar-sign"></i> Monto</label>
                        <input type="number" name="importe" step="0.01" min="0.01" placeholder="0.00" required>
                    </div>

                    <button type="submit" class="btn-realizar deposito">
                        <i class="fas fa-check-circle"></i>
                        Realizar Depósito
                    </button>
                </form>
            </div>

            <!-- Tab 2: Retiro -->
            <div class="op-content" id="retiro">
                <form action="<%= request.getContextPath() %>/operacion" method="post">
                    <input type="hidden" name="action" value="retiro">
                    
                    <div class="form-field">
                        <label><i class="fas fa-credit-card"></i> Cuenta</label>
                        <select name="cuenta" required>
                            <option value="">Seleccione una cuenta</option>
                            <%
                            if (cuentas != null) {
                                for (Cuenta c : cuentas) {
                                    if (c == null || c.getChr_cuencodigo() == null) continue;
                                    String sel = (cuentaSeleccionada != null && cuentaSeleccionada.equals(c.getChr_cuencodigo())) ? "selected" : "";
                                    String nombreCta = c.getNombreCliente() != null ? c.getNombreCliente() : 
                                                      (c.getVch_cliecodigo() != null ? c.getVch_cliecodigo() : "Cliente");
                            %>
                            <option value="<%= c.getChr_cuencodigo() %>" <%= sel %>>
                                <%= c.getChr_cuencodigo() %> - <%= nombreCta %>
                            </option>
                            <%
                                }
                            }
                            %>
                        </select>
                    </div>

                    <div class="form-field">
                        <label><i class="fas fa-dollar-sign"></i> Monto</label>
                        <input type="number" name="importe" step="0.01" min="0.01" placeholder="0.00" required>
                    </div>

                    <button type="submit" class="btn-realizar retiro" onclick="return mostrarCarga(event);">
                        <i class="fas fa-check-circle"></i>
                        Realizar Retiro
                    </button>
                </form>
            </div>

            <!-- Tab 3: Transferencia -->
            <div class="op-content" id="transferencia">
                <form action="<%= request.getContextPath() %>/operacion" method="post">
                    <input type="hidden" name="action" value="transferencia">
                    
                    <div class="form-field">
                        <label><i class="fas fa-credit-card"></i> Cuenta Origen</label>
                        <select name="cuentaOrigen" required>
                            <option value="">Seleccione cuenta origen</option>
                            <%
                            if (cuentas != null) {
                                for (Cuenta c : cuentas) {
                                    String sel = (cuentaSeleccionada != null && cuentaSeleccionada.equals(c.getChr_cuencodigo())) ? "selected" : "";
                            %>
                            <option value="<%= c.getChr_cuencodigo() %>" <%= sel %>>
                                <%= c.getChr_cuencodigo() %> - <%= c.getNombreCliente() != null ? c.getNombreCliente() : c.getVch_cliecodigo() %>
                            </option>
                            <%
                                }
                            }
                            %>
                        </select>
                    </div>

                    <div class="form-field">
                        <label><i class="fas fa-credit-card"></i> Cuenta Destino</label>
                        <input type="text" name="cuentaDestino" placeholder="Número de cuenta destino" required>
                    </div>

                    <div class="form-field">
                        <label><i class="fas fa-dollar-sign"></i> Monto</label>
                        <input type="number" name="importe" step="0.01" min="0.01" placeholder="0.00" required>
                    </div>

                    <button type="submit" class="btn-realizar transferencia">
                        <i class="fas fa-check-circle"></i>
                        Realizar Transferencia
                    </button>
                </form>
            </div>
        </section>

        <!-- ========== 5. PANEL INFERIOR - HISTORIAL ========== -->
        <section class="historial-panel">
            <h3>Historial de Transacciones</h3>

            <div class="historial-container">
                <%
                if (movimientos != null && !movimientos.isEmpty()) {
                    for (Movimiento mov : movimientos) {
                        String accion = mov.getAccion() != null ? mov.getAccion() : "";
                        String clase = accion.equalsIgnoreCase("INGRESO") ? "ingreso" : "salida";
                        String icono = accion.equalsIgnoreCase("INGRESO") ? "⬇" : "⬆";
                        String signo = accion.equalsIgnoreCase("INGRESO") ? "+ " : "- ";
                %>
                <div class="transaccion-item <%= clase %>">
                    <div class="transaccion-icono"><%= icono %></div>
                    <div class="transaccion-detalles">
                        <div class="transaccion-tipo"><%= mov.getTipo() %></div>
                        <div class="transaccion-fecha">
                            <i class="far fa-calendar"></i>
                            <%= mov.getFecha() %>
                            <span class="transaccion-ref">• Ref: <%= mov.getNromov() %></span>
                        </div>
                    </div>
                    <div class="transaccion-monto"><%= signo %>$<%= String.format("%.2f", mov.getImporte()) %></div>
                </div>
                <%
                    }
                } else {
                %>
                <div class="historial-empty">
                    <i class="fas fa-clipboard-list"></i>
                    <p>Seleccione una cuenta para ver el historial</p>
                </div>
                <%
                }
                %>
            </div>
        </section>

    </main>

    <!-- ========== 6. CONTENEDOR DE TOASTS ========== -->
    <div class="toast-area" id="toastArea"></div>

    <!-- ========== 7. OVERLAY DE CARGA ========== -->
    <div class="loading-overlay" id="loadingOverlay">
        <div class="loading-spinner">
            <div class="spinner"></div>
            <p class="loading-text">Procesando operación...</p>
            <p class="loading-subtext">Por favor espere</p>
        </div>
    </div>

    <script>
        // Variables globales
        let stompClient = null;
        const empleado = '<%= usuario %>';
        
        // ========== CAMBIAR CAJERO ==========
        function cambiarCajero(codigoEmpleado) {
            fetch('<%= request.getContextPath() %>/cambiarCajero', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'codigoEmpleado=' + codigoEmpleado
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    console.log('Cajero cambiado a: ' + codigoEmpleado);
                    // Mostrar notificación
                    mostrarNotificacion('Cajero cambiado exitosamente a ' + codigoEmpleado, 'success');
                } else {
                    console.error('Error al cambiar cajero');
                    mostrarNotificacion('Error al cambiar cajero', 'error');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                mostrarNotificacion('Error de conexión', 'error');
            });
        }
        
        function mostrarNotificacion(mensaje, tipo) {
            // Crear elemento de notificación
            const notif = document.createElement('div');
            notif.style.cssText = 'position: fixed; top: 80px; right: 20px; padding: 15px 25px; border-radius: 8px; z-index: 10000; font-weight: 500; box-shadow: 0 4px 12px rgba(0,0,0,0.15);';
            notif.style.background = tipo === 'success' ? '#10b981' : '#ef4444';
            notif.style.color = 'white';
            notif.textContent = mensaje;
            document.body.appendChild(notif);
            setTimeout(() => notif.remove(), 3000);
        }

        // ========== MOSTRAR/OCULTAR CARGA ==========
        function mostrarCarga(event) {
            const form = event.target.closest('form');
            if (form && form.checkValidity()) {
                document.getElementById('loadingOverlay').classList.add('active');
                return true;
            }
            return true;
        }

        function ocultarCarga() {
            document.getElementById('loadingOverlay').classList.remove('active');
        }

        // Agregar evento a todos los formularios
        document.addEventListener('DOMContentLoaded', function() {
            const forms = document.querySelectorAll('form[action*="/operacion"]');
            forms.forEach(form => {
                form.addEventListener('submit', function(e) {
                    if (this.checkValidity()) {
                        document.getElementById('loadingOverlay').classList.add('active');
                    }
                });
            });
        });

        // ========== FUNCIONES DE TABS ==========
        function cambiarTab(tabName) {
            // Remover active de todos
            document.querySelectorAll('.op-tab').forEach(t => t.classList.remove('active'));
            document.querySelectorAll('.op-content').forEach(c => c.classList.remove('active'));
            
            // Activar seleccionado
            event.target.classList.add('active');
            document.getElementById(tabName).classList.add('active');
        }

        // ========== SELECCIONAR CUENTA ==========
        function seleccionarCuenta(codigo) {
            window.location.href = '<%= request.getContextPath() %>/menu?cuenta=' + codigo;
        }

        // ========== BUSCAR CUENTAS ==========
        function buscarCuentas() {
            const filtro = document.getElementById('searchInput').value.toUpperCase();
            const items = document.querySelectorAll('.cuenta-item');

            items.forEach(item => {
                const codigo = item.dataset.codigo;
                const titular = item.dataset.titular;
                const texto = (codigo + ' ' + titular).toUpperCase();

                if (texto.includes(filtro)) {
                    item.style.display = '';
                } else {
                    item.style.display = 'none';
                }
            });
        }

        // ========== SISTEMA DE TOASTS ==========
        function mostrarToast(tipo, titulo, mensaje) {
            const area = document.getElementById('toastArea');
            const toast = document.createElement('div');
            toast.className = `toast ${tipo}`;
            
            const iconos = {
                success: 'fa-check-circle',
                error: 'fa-times-circle',
                warning: 'fa-exclamation-triangle',
                info: 'fa-info-circle'
            };
            
            toast.innerHTML = `
                <div class="toast-icono">
                    <i class="fas ${iconos[tipo]}"></i>
                </div>
                <div class="toast-body">
                    <div class="toast-title">${titulo}</div>
                    <div class="toast-mensaje">${mensaje}</div>
                </div>
                <div class="toast-cerrar" onclick="this.parentElement.remove()">
                    <i class="fas fa-times"></i>
                </div>
            `;
            
            area.appendChild(toast);
            
            // Auto-remover después de 5 segundos
            setTimeout(() => {
                if (toast.parentElement) {
                    toast.remove();
                }
            }, 5000);
        }

        // ========== WEBSOCKET ==========
        function conectarWebSocket() {
            try {
                const socket = new SockJS('http://localhost:8085/ws-eureka');
                stompClient = Stomp.over(socket);
                
                stompClient.connect({}, function(frame) {
                    console.log('WebSocket conectado:', frame);
                    actualizarEstadoWS(true);
                    
                    // Suscribirse a notificaciones
                    stompClient.subscribe('/topic/cuentas', function(mensaje) {
                        console.log('Mensaje WebSocket recibido:', mensaje);
                        console.log('Body del mensaje:', mensaje.body);
                        const data = JSON.parse(mensaje.body);
                        console.log('Datos parseados:', data);
                        procesarNotificacion(data);
                    });
                    
                    mostrarToast('success', 'Conexión Establecida', 'WebSocket conectado correctamente');
                }, function(error) {
                    console.error('Error WebSocket:', error);
                    actualizarEstadoWS(false);
                    
                    // Reintentar en 5 segundos
                    setTimeout(conectarWebSocket, 5000);
                });
            } catch (error) {
                console.error('Error al iniciar WebSocket:', error);
                actualizarEstadoWS(false);
                
                // Reintentar en 5 segundos
                setTimeout(conectarWebSocket, 5000);
            }
        }

        function actualizarEstadoWS(conectado) {
            const indicator = document.getElementById('wsIndicator');
            const text = document.getElementById('wsText');
            
            if (conectado) {
                indicator.classList.remove('desconectado');
                indicator.classList.add('conectado');
                text.textContent = 'Conectado';
            } else {
                indicator.classList.remove('conectado');
                indicator.classList.add('desconectado');
                text.textContent = 'Desconectado';
            }
        }

        function procesarNotificacion(data) {
            console.log('=== PROCESANDO NOTIFICACION ===');
            console.log('Tipo:', data.tipo);
            console.log('Codigo Cuenta:', data.codigoCuenta);
            console.log('Datos completos:', JSON.stringify(data, null, 2));
            
            if (data.tipo === 'BLOQUEO' || data.action === 'lock') {
                console.log('BLOQUEO detectado - cuenta:', data.codigoCuenta);
                
                mostrarToast('warning', 'Cuenta Bloqueada', 
                    `La cuenta ${data.codigoCuenta || data.accountCode} está siendo utilizada en este momento`);
                actualizarEstadoCuenta(data.codigoCuenta || data.accountCode, 'bloqueada', null);
            } 
            else if (data.tipo === 'DESBLOQUEO' || data.action === 'unlock') {
                console.log('DESBLOQUEO detectado - cuenta:', data.codigoCuenta);
                mostrarToast('info', 'Cuenta Liberada', 
                    `La cuenta ${data.codigoCuenta || data.accountCode} está disponible nuevamente`);
                actualizarEstadoCuenta(data.codigoCuenta || data.accountCode, 'disponible', null);
            }
            else if (data.tipo === 'ACTUALIZACION' || data.tipo === 'TRANSACCION') {
                console.log('ACTUALIZACION detectada - cuenta:', data.codigoCuenta);
                mostrarToast('success', 'Transacción Realizada', 
                    `Cuenta ${data.codigoCuenta || data.accountCode} actualizada`);
                // Recargar la página para obtener los nuevos datos
                window.location.reload();
            } else {
                console.warn('Tipo de notificación desconocido:', data.tipo);
            }
        }

        function actualizarEstadoCuenta(codigo, estado, bloqueador) {
            console.log('=== ACTUALIZANDO ESTADO CUENTA ===');
            console.log('Codigo raw:', codigo);
            console.log('Estado:', estado);
            console.log('Bloqueador:', bloqueador);
            
            // Limpiar código de posibles espacios
            codigo = codigo ? codigo.trim() : '';
            console.log('Codigo limpio:', codigo);
            
            // Buscar por múltiples estrategias
            let item = document.querySelector(`.cuenta-item[data-codigo="${codigo}"]`);
            console.log('Búsqueda 1 - por data-codigo exacto:', item);
            
            if (!item) {
                // Intentar buscar ignorando espacios
                const allItems = document.querySelectorAll('.cuenta-item');
                console.log('Total items encontrados:', allItems.length);
                for (let i = 0; i < allItems.length; i++) {
                    const itemCodigo = allItems[i].getAttribute('data-codigo');
                    console.log(`Item ${i}: data-codigo="${itemCodigo}"`);
                    if (itemCodigo && itemCodigo.trim() === codigo) {
                        item = allItems[i];
                        console.log('Item encontrado en iteración manual!');
                        break;
                    }
                }
            }
            
            if (item) {
                console.log('ELEMENTO ENCONTRADO, actualizando...');
                
                // Preservar la clase 'selected' si existe
                const isSelected = item.classList.contains('selected');
                
                // Remover todas las clases de estado primero
                item.classList.remove('disponible', 'bloqueada');
                
                // Agregar la nueva clase de estado
                item.classList.add(estado);
                
                // Re-agregar selected si existía
                if (isSelected) {
                    item.classList.add('selected');
                }
                
                console.log('Clase actualizada a:', item.className);
                console.log('Estado aplicado:', estado);
                
                const badge = item.querySelector('.cuenta-status-badge');
                if (badge) {
                    badge.classList.remove('disponible', 'bloqueada');
                    badge.classList.add(estado);
                    badge.innerHTML = estado === 'disponible' 
                        ? '<i class="fas fa-check"></i> Disponible'
                        : '<i class="fas fa-lock"></i> Bloqueada';
                    console.log('Badge actualizado:', badge.innerHTML);
                }
                
                // Forzar reflow del navegador
                item.offsetHeight;
            } else {
                console.error('❌ NO SE ENCONTRO LA CUENTA CON CODIGO:', codigo);
                console.error('Listando todos los data-codigo disponibles:');
                document.querySelectorAll('.cuenta-item').forEach(el => {
                    console.error('  - "' + el.getAttribute('data-codigo') + '"');
                });
            }
        }

        // ========== INICIALIZAR AL CARGAR ==========
        window.addEventListener('DOMContentLoaded', function() {
            // Conectar WebSocket
            conectarWebSocket();
        });

        // Desconectar WebSocket al cerrar
        window.addEventListener('beforeunload', function() {
            if (stompClient !== null) {
                stompClient.disconnect();
            }
        });
    </script>

</body>
</html>
