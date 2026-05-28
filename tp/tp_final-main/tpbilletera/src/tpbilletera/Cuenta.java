package tpbilletera;

import java.util.ArrayList;
import java.util.List;

public abstract class Cuenta {

    protected String cvu;
    protected String alias;

    protected double saldo;

    protected Usuario titular;
    
    protected int volumenActividades;
    
    protected List<Actividad> actividades;

    public Cuenta(String cvu, String alias, Usuario titular) {

        if (cvu == null || cvu.isEmpty()) {
            throw new RuntimeException("CVU inválido");
        }

        if (alias == null || alias.isEmpty()) {
            throw new RuntimeException("Alias inválido");
        }

        this.cvu = cvu;
        this.alias = alias;
        this.titular = titular;
        actividades = new ArrayList<>();
        saldo = 0;
        volumenActividades = 0;
    }

    public void depositar(double monto) {

        if (monto <= 0) {
            throw new IllegalArgumentException("Monto inválido");
        }

        saldo += monto;
    }

    public void extraer(double monto) {

        if (!puedeExtraer(monto)) {
            throw new IllegalStateException("Saldo insuficiente");
        }

        saldo -= monto;
    }

    public void transferir(Cuenta destino, double monto) {

        extraer(monto);

        destino.depositar(monto);
    }

    protected boolean puedeExtraer(double monto) {
        return saldo >= monto;
    }

    public boolean sosLaCuenta(String cvu) {
        return this.cvu.equals(cvu);
    }

    public double consultarSaldo() {
        return saldo;
    }
    public String titular() {

        return titular.identificacion();
    }
    public String obtenerCvu() {
        return cvu;
    }
    public void registrarActividad(Actividad actividad) {

        actividades.add(actividad);

        volumenActividades++;
    }
    public boolean tieneMasVolumenQue(Cuenta otraCuenta) {

        return volumenActividades > otraCuenta.volumenActividades;
    }
    public List<String> consultarHistorial() {

        List<String> lista = new ArrayList<>();

        for (Actividad actividad : actividades) {

            lista.add(actividad.toString());
        }

        return lista;
    }
    public String obtenerIdentificadorFormatead0 () {
    	return this.titular.identificacion() + " (" + this.cvu + ") ";
    }
    

    @Override
    public String toString() {

        return alias + " (" + cvu + ")";
    }
}