package tpbilletera;


public class CuentaRegular extends Cuenta {

    private static final double LIMITE = 5000000;

    public CuentaRegular(String cvu, String alias, Usuario titular) {

        super(cvu, alias, titular);
    }

    @Override
    public void depositar(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("Monto inválido"); 
        }
        if (saldo + monto > LIMITE) {
            throw new IllegalStateException("Supera el límite de saldo");
        }
        
        super.depositar(monto);
    }
    @Override
    public String toString() {

        return "Regular: " + alias + " (" + cvu + ")";
    }
}

