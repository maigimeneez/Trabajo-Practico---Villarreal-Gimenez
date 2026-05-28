package tpbilletera;


public class VinculadaDivisa extends Inversion {

    private String divisaReferencia;

    private double tasaSobreDivisa;

    public VinculadaDivisa(Cuenta cuentaOrigen,
                           double monto,
                           int plazo,
                           String divisaReferencia,
                           double tasaSobreDivisa) {

        super(cuentaOrigen, monto, plazo);

        if (divisaReferencia == null || divisaReferencia.isEmpty()) {
            throw new RuntimeException("Divisa inválida");
        }

        if (tasaSobreDivisa <= 0) {
            throw new RuntimeException("Tasa inválida");
        }

        this.divisaReferencia = divisaReferencia;
        this.tasaSobreDivisa = tasaSobreDivisa;
    }

    public double calcularRendimiento() {

        return monto + (monto * tasaSobreDivisa / 100);
    }
    @Override
    public double calcularInteresesPrecancelados() {
        long diasPasados = java.time.temporal.ChronoUnit.DAYS.between(this.fecha, Utilitarios.hoy());
    
        double cotizacionInicial = 1000.0; 
        
        double dolaresInvertidos = this.monto / cotizacionInicial;
        
        double interesDolares = dolaresInvertidos * (this.tasaSobreDivisa / 365.0) * diasPasados;
        double interesDolaresPenalizado = interesDolares / 2.0;
        
        double totalDolares = dolaresInvertidos + interesDolaresPenalizado;
        
        double cotizacionHoy = Utilitarios.consultarCotizacion("USD");
        double totalPesosHoy = totalDolares * cotizacionHoy;
        
        return totalPesosHoy - this.monto;
    }

    @Override
    public String toString() {

        return datosBase("Divisa " + divisaReferencia);
    }
}
