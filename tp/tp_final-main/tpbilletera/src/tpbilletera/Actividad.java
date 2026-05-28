package tpbilletera;

import java.time.LocalDate;

public abstract class Actividad {

    protected LocalDate fecha;

    protected double monto;

    public Actividad(double monto) {

        if (monto <= 0) {
            throw new RuntimeException("Monto inválido");
        }

        this.monto = monto;

        fecha = LocalDate.now();
    }

    public boolean fueRealizadaEn(LocalDate fecha) {

        return this.fecha.equals(fecha);
    }

    @Override
    public abstract String toString();
}
