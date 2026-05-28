package tpbilletera;


public class Transferencia extends Actividad {

    private Cuenta origen;

    private Cuenta destino;

    public Transferencia(Cuenta origen,
                         Cuenta destino,
                         double monto) {

        super(monto);

        if (origen == null || destino == null) {
            throw new RuntimeException("Cuenta inválida");
        }

        if (origen == destino) {
            throw new RuntimeException("No puede transferirse a la misma cuenta");
        }

        this.origen = origen;
        this.destino = destino;

        origen.transferir(destino, monto);
    }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append("fecha: ").append(fecha).append("\n");

        sb.append("origen: ")
          .append(origen.titular())
          .append(" (")
          .append(origen.obtenerCvu())
          .append(")\n");

        sb.append("destino: ")
          .append(destino.titular())
          .append(" (")
          .append(destino.obtenerCvu())
          .append(")\n");

        sb.append("monto: ")
          .append(monto)
          .append("\n");

        sb.append("[Aprobado]");

        return sb.toString();
    }
}