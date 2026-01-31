package ec.edu.monster.model;

public class Cuenta {
    private String chr_cuencodigo;
    private String vch_cliecodigo;
    private String vch_emplcreacuenta;
    private String vch_monecodigo;
    private String dtt_cuenfechacreacion;
    private double dec_cuensaldo;
    private String chr_cuenestado;
    private int int_cuencontmov;
    private String chr_cuenclaveacceso;
    
    // Campos adicionales para información del cliente
    private String nombreCliente;
    private String tipoMoneda;
    
    // Campos de bloqueo
    private boolean bloqueada;
    private String bloqueadaPor;
    
    // Getters y setters
    public String getChr_cuencodigo() {
        return chr_cuencodigo;
    }

    public void setChr_cuencodigo(String chr_cuencodigo) {
        this.chr_cuencodigo = chr_cuencodigo;
    }

    public String getVch_cliecodigo() {
        return vch_cliecodigo;
    }

    public void setVch_cliecodigo(String vch_cliecodigo) {
        this.vch_cliecodigo = vch_cliecodigo;
    }

    public String getVch_emplcreacuenta() {
        return vch_emplcreacuenta;
    }

    public void setVch_emplcreacuenta(String vch_emplcreacuenta) {
        this.vch_emplcreacuenta = vch_emplcreacuenta;
    }

    public String getVch_monecodigo() {
        return vch_monecodigo;
    }

    public void setVch_monecodigo(String vch_monecodigo) {
        this.vch_monecodigo = vch_monecodigo;
    }

    public String getDtt_cuenfechacreacion() {
        return dtt_cuenfechacreacion;
    }

    public void setDtt_cuenfechacreacion(String dtt_cuenfechacreacion) {
        this.dtt_cuenfechacreacion = dtt_cuenfechacreacion;
    }

    public double getDec_cuensaldo() {
        return dec_cuensaldo;
    }

    public void setDec_cuensaldo(double dec_cuensaldo) {
        this.dec_cuensaldo = dec_cuensaldo;
    }

    public String getChr_cuenestado() {
        return chr_cuenestado;
    }

    public void setChr_cuenestado(String chr_cuenestado) {
        this.chr_cuenestado = chr_cuenestado;
    }

    public int getInt_cuencontmov() {
        return int_cuencontmov;
    }

    public void setInt_cuencontmov(int int_cuencontmov) {
        this.int_cuencontmov = int_cuencontmov;
    }

    public String getChr_cuenclaveacceso() {
        return chr_cuenclaveacceso;
    }

    public void setChr_cuenclaveacceso(String chr_cuenclaveacceso) {
        this.chr_cuenclaveacceso = chr_cuenclaveacceso;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTipoMoneda() {
        return tipoMoneda;
    }

    public void setTipoMoneda(String tipoMoneda) {
        this.tipoMoneda = tipoMoneda;
    }

    public boolean isBloqueada() {
        return bloqueada;
    }

    public void setBloqueada(boolean bloqueada) {
        this.bloqueada = bloqueada;
    }

    public String getBloqueadaPor() {
        return bloqueadaPor;
    }

    public void setBloqueadaPor(String bloqueadaPor) {
        this.bloqueadaPor = bloqueadaPor;
    }
}
