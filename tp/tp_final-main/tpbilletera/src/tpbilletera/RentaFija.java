package tpbilletera;

public class RentaFija extends Inversion {

    private double tasaInteres;

    public RentaFija(Cuenta cuentaOrigen, double monto,int plazo, double tasaInteres) {

        super(cuentaOrigen, monto, plazo);

        if (tasaInteres <= 0) {
            throw new RuntimeException("Tasa inválida");
        }

        this.tasaInteres = tasaInteres;
    }

    public double calcularRendimiento() {

        return monto + (monto * tasaInteres / 100);
    }
    @Override
    public double calcularInteresesPrecancelados() {
        // Calcula cuántos días pasaron realmente desde que se creó hasta hoy
        long diasPasados = java.time.temporal.ChronoUnit.DAYS.between(this.fecha, Utilitarios.hoy());

        // monto x (TNA / 365) * dias_pasados
        double interesesTotales = this.monto * (0.20 / 365) * diasPasados;

        // Se penaliza dividiendo a la mitad por ser precancelado
        return interesesTotales / 2;
    }

    @Override
    public String toString() {

        return datosBase("Renta Fija");
    }
}