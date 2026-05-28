package tpbilletera;

public abstract class Inversion extends Actividad {

    protected Cuenta cuentaOrigen;

    protected int plazo;
    
    protected int id;

    protected boolean activa;

    private static int siguienteId = 1;

    public Inversion(Cuenta cuentaOrigen,double monto,int plazo) {

        super(monto);

        if (cuentaOrigen == null) {
            throw new RuntimeException("Cuenta inválida");
        }

        if (plazo <= 0) {
            throw new RuntimeException("Plazo inválido");
        }

        this.cuentaOrigen = cuentaOrigen;
        this.plazo = plazo;
        id = siguienteId++;
        activa = true;

        cuentaOrigen.extraer(monto);
    }
    public boolean tenesElId(int id) {

        return this.id == id;
    }
    
    public boolean estaActiva() {

        return activa;
    }
    
    public void precancelar() {

        if (!activa) {
            throw new RuntimeException("La inversión no está activa");
        }

        activa = false;
    }
//    public double recuperarMonto() {
//
//        return monto;
//    }
    public void descontarMontoInvertido (Usuario usuario) {
    	usuario.descontarInversion(this.monto);
    }
    public int obtenerId() {

        return id;
    }
    public boolean perteneceALaCuenta(String cvu) {

        return cuentaOrigen.sosLaCuenta(cvu);
    }
    public void devolverDinero() {
        double totalAIntercambiar = monto + calcularInteresesPrecancelados();
        cuentaOrigen.depositar(totalAIntercambiar);
    }
    protected String datosBase(String descripcion) {

        StringBuilder sb = new StringBuilder();

        sb.append("Inversion:\n");
        
        sb.append("fecha: ")
          .append(fecha)
          .append("\n");

        sb.append("origen: ");
        sb.append(cuentaOrigen.obtenerIdentificadorFormatead0())
//          .append(cuentaOrigen.titular())
//          .append(" (")
//          .append(cuentaOrigen.obtenerCvu())
          .append(")\n");

        sb.append("desc: ")
          .append(descripcion)
          .append("\n");

        sb.append("monto: ")
          .append(monto)
          .append("\n");

        sb.append("plazo: ")
          .append(plazo)
          .append("\n");

        sb.append("[Aprobado]");

        return sb.toString();
    }
    public abstract double calcularInteresesPrecancelados();

    @Override
    public abstract String toString();
}
