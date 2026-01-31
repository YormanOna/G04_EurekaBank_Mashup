package ec.edu.monster.model;

public class Cuenta {
    private String codigo;
    private String titular;
    private double saldo;
    private String moneda;
    private String estado;
    private boolean bloqueada;
    private String bloqueadaPor;
    
    public Cuenta() {
    }
    
    public Cuenta(String codigo, String titular, double saldo, String moneda, String estado) {
        this.codigo = codigo;
        this.titular = titular;
        this.saldo = saldo;
        this.moneda = moneda;
        this.estado = estado;
    }
    
    public String getCodigo() {
        return codigo;
    }
    
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    
    public String getTitular() {
        return titular;
    }
    
    public void setTitular(String titular) {
        this.titular = titular;
    }
    
    public double getSaldo() {
        return saldo;
    }
    
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    
    public String getMoneda() {
        return moneda;
    }
    
    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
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
    
    @Override
    public String toString() {
        return codigo + " - " + titular;
    }
}
