package tpbilletera;

public class CuentaPremium extends Cuenta{
    
//	private static final double saldo = 500000;

	public CuentaPremium(String cvu, String alias, Usuario titular) {
		super(cvu, alias, titular);
	}

//	@Override
//	public boolean puedeExtraer(double monto) {
//
//	    return saldo >= monto;
//	}

    @Override
    public String toString() {

        return "Premium: " + alias + " (" + cvu + ")";
    }
}

