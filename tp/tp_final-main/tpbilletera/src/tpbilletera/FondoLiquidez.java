package tpbilletera;

public class FondoLiquidez extends Inversion {

    private boolean precancelable;

    public FondoLiquidez(Cuenta cuentaOrigen,
                         double monto,
                         int plazo) {

        super(cuentaOrigen, monto, plazo);

        if (monto < 20000000) {
            throw new RuntimeException("Monto insuficiente");
        }

        if (!(cuentaOrigen instanceof CuentaCorporativa)) {
            throw new RuntimeException("Solo para cuentas corporativas");
        }

        precancelable = false;
    }

    public boolean esPrecancelable() {

        return precancelable;
    }
    @Override
    public double calcularInteresesPrecancelados() {
        // Calcula cuántos días pasaron realmente desde que se creó hasta hoy
        long diasPasados = java.time.temporal.ChronoUnit.DAYS.between(this.fecha, Utilitarios.hoy());

        // monto x (TNA / 365) * dias_pasados
        double interesesTotales = this.monto * (0.08 / 365) * diasPasados;

        // Se penaliza dividiendo a la mitad por ser precancelado
        return interesesTotales / 2;
    }

    @Override
    public String toString() {

        return datosBase("Fondo Liquidez");
    }
}
