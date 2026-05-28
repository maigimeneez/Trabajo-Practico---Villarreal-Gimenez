package tpbilletera;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public  class Sistema implements IBilletera {

    private List<Usuario> usuarios;

    private List<Empresa> empresas;

    private List<Actividad> historial;
    
    private Map<String, Cuenta> cuentasPorCvu;

    private Map<String, String> aliasACvu;
    
    private List<Inversion> inversiones;

    public Sistema() {

        usuarios = new ArrayList<>();

        empresas = new ArrayList<>();

        historial = new ArrayList<>();
        
        cuentasPorCvu = new HashMap<>();

        aliasACvu = new HashMap<>();
        
        inversiones = new ArrayList<>();
    }

    @Override
    public void registrarUsuario(String dni,
                                 String nombre,
                                 String telefono,
                                 String email) {

        if (buscarUsuario(dni) != null) {
            throw new RuntimeException("Usuario ya registrado");
        }

        Usuario usuario =new Usuario(dni,nombre,telefono,email);

        usuarios.add(usuario);
    }

    @Override
    public String crearCuentaRegular(String dniUsuario,String alias) {

        Usuario usuario = buscarUsuario(dniUsuario);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario inexistente");
        }
        validarAlias(alias);

        Cuenta cuenta =
                new CuentaRegular(generarCvu(),alias,usuario);

        usuario.agregarCuenta(cuenta);
        
        cuentasPorCvu.put(cuenta.obtenerCvu(), cuenta);

        aliasACvu.put(alias, cuenta.obtenerCvu());

        return cuenta.obtenerCvu();
    }
    
    @Override
    public String crearCuentaPremium(String dniUsuario,String alias,double depositoInicial) {

        Usuario usuario = buscarUsuario(dniUsuario);

        if (usuario == null) {
            throw new RuntimeException("Usuario inexistente");
        }
        validarAlias(alias);
        
        if (depositoInicial < 500000) { 
            throw new IllegalArgumentException("Monto inicial insuficiente para Cuenta Premium");
        }


        CuentaPremium cuenta = new CuentaPremium(generarCvu(),alias, usuario);

        cuenta.depositar(depositoInicial);

        usuario.agregarCuenta(cuenta);
        
        cuentasPorCvu.put(cuenta.obtenerCvu(), cuenta);

        aliasACvu.put(alias, cuenta.obtenerCvu());

        return cuenta.obtenerCvu();
    }

    @Override
    public String crearCuentaCorporativa(String dniUsuario,String alias,String cuitEmpresa) {

        Usuario usuario = buscarUsuario(dniUsuario);

        Empresa empresa = buscarEmpresa(cuitEmpresa);

        if (usuario == null) {
            throw new RuntimeException("Usuario inexistente");
        }

        if (empresa == null) {
            throw new RuntimeException("Empresa inexistente");
        }
        validarAlias(alias);
        
        if (!empresa.estaAutorizado(dniUsuario)) {
        	throw new RuntimeException ("El usuario no esta autorizado a operar en nombre de esta empresa");
        }
        
        Cuenta cuenta =  new CuentaCorporativa(generarCvu(),alias,usuario,cuitEmpresa);

        usuario.agregarCuenta(cuenta);
        
        cuentasPorCvu.put(cuenta.obtenerCvu(), cuenta);

        aliasACvu.put(alias, cuenta.obtenerCvu());

        return cuenta.obtenerCvu();
    }

    @Override
    public double obtenerSaldoDisponible(String cvu) {

        Cuenta cuenta = buscarCuenta(cvu);

        if (cuenta == null) {
            throw new RuntimeException("Cuenta inexistente");
        }

        return cuenta.consultarSaldo();
    }

    @Override
    public void realizarTransferencia(String cvuOrigen,
                                      String cvuDestino,
                                      double monto) {

        Cuenta origen = buscarCuenta(cvuOrigen);

        Cuenta destino = buscarCuenta(cvuDestino);

        if (origen == null || destino == null) {
            throw new RuntimeException("Cuenta inexistente");
        }

        Transferencia transferencia =
                new Transferencia(origen,
                                  destino,
                                  monto);

        historial.add(transferencia);
        
        origen.registrarActividad(transferencia);

        destino.registrarActividad(transferencia);
    }

    @Override
    public List<String> consultarHistorialGlobal() {

        List<String> lista = new ArrayList<>();

        for (Actividad actividad : historial) {

            lista.add(actividad.toString());
        }

        return lista;
    }

    private Usuario buscarUsuario(String dni) {

        for (Usuario usuario : usuarios) {

            if (usuario.sosElUsuario(dni)) {
                return usuario;
            }
        }

        return null;
    }

    private Empresa buscarEmpresa(String cuit) {

        for (Empresa empresa : empresas) {

            if (empresa.sosLaEmpresa(cuit)) {
                return empresa;
            }
        }

        return null;
    }

    private Cuenta buscarCuenta(String cvu) {

        return cuentasPorCvu.get(cvu);
    }

    private String generarCvu() {

        return Utilitarios.generarSiguienteCvu();
    }
    
	private void validarAlias(String alias) {

        if (alias == null || alias.isEmpty()) {
            throw new RuntimeException("Alias inválido");
        }

        if (aliasACvu.containsKey(alias)) {
            throw new RuntimeException("Alias ya registrado");
        }
    }

	@Override
	public void registrarEmpresa(String cuit,
	                             String nombreFantasia,
	                             String telefono,
	                             String email,
	                             String nombreContacto) {

	    if (buscarEmpresa(cuit) != null) {
	        throw new RuntimeException("Empresa ya registrada");
	    }

	    Empresa empresa =
	            new Empresa(cuit,
	                        nombreFantasia,
	                        telefono,
	                        email,
	                        nombreContacto);

	    empresas.add(empresa);
	}

	@Override
	public void agregarPersonaAutorizada(String cuitEmpresa, String dniAutorizado) {

        Empresa empresa = buscarEmpresa(cuitEmpresa);

        if (empresa == null) {
            throw new RuntimeException("Empresa inexistente");
        }

        empresa.agregarAutorizado(dniAutorizado);
    }
	
	@Override
	public List<String> obtenerCuentas(String dniUsuario) {

	    Usuario usuario = buscarUsuario(dniUsuario);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    return usuario.consultarCuentas();
	}
	
 	private Inversion buscarInversion(int id) {

	    for (Inversion inversion : inversiones) {

	        if (inversion.tenesElId(id)) {
	            return inversion;
	        }
	    }

	    return null;
	}

	@Override
	public int realizarInversionRentaFija(String dni,String cvu,double monto,int plazoDias) {

	    Usuario usuario = buscarUsuario(dni);

	    Cuenta cuenta = buscarCuenta(cvu);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    if (cuenta == null) {
	        throw new RuntimeException("Cuenta inexistente");
	    }

	    Inversion inversion = new RentaFija(cuenta,monto,plazoDias,10);

	    inversiones.add(inversion);

	    historial.add(inversion);
	    
	    cuenta.registrarActividad(inversion);
	    
	    usuario.registrarInversion(monto);

	    return inversion.id;
	}

	@Override
	public int realizarInversionDivisa(String dni,String cvu,double monto,int plazoDias,String divisa,double tasa) {

	    Usuario usuario = buscarUsuario(dni);

	    Cuenta cuenta = buscarCuenta(cvu);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    if (cuenta == null) {
	        throw new RuntimeException("Cuenta inexistente");
	    }

	    Inversion inversion =
	            new VinculadaDivisa(cuenta,
	                                monto,
	                                plazoDias,
	                                divisa,
	                                tasa);

	    inversiones.add(inversion);

	    historial.add(inversion);
	    
	    cuenta.registrarActividad(inversion);

	    usuario.registrarInversion(monto);

	    return inversion.obtenerId();
	}

	@Override
	public int realizarInversionLiquidez(String dni,String cvu,double monto,int plazoDias) {

	    Usuario usuario = buscarUsuario(dni);

	    Cuenta cuenta = buscarCuenta(cvu);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    if (cuenta == null) {
	        throw new RuntimeException("Cuenta inexistente");
	    }
	    if (monto < 20000000) {
	        throw new IllegalArgumentException(
	                "Monto mínimo inválido"
	        );
	    }
	    if (!(cuenta instanceof CuentaCorporativa)) {
	        throw new IllegalArgumentException(
	                "Solo cuentas corporativas"
	        );
	    }

	    Inversion inversion = new FondoLiquidez(cuenta,monto,plazoDias);
	    
	    inversiones.add(inversion);

	    historial.add(inversion);
	    
	    cuenta.registrarActividad(inversion);

	    usuario.registrarInversion(monto);

	    return inversion.obtenerId();
	}

	@Override
	public void precancelarInversion(String dni, String cvu, int idInversion) {

	    Usuario usuario = buscarUsuario(dni);

	    Cuenta cuenta = buscarCuenta(cvu);

	    Inversion inversion = buscarInversion(idInversion);

	    if (idInversion <= 0) {
	        throw new IllegalArgumentException(
	                "ID de inversión inválido"
	        );
	    }

	    if (usuario == null) {
	        throw new IllegalArgumentException(
	                "Usuario inexistente"
	        );
	    }

	    if (cuenta == null) {
	        throw new IllegalArgumentException(
	                "Cuenta inexistente"
	        );
	    }

	    if (inversion == null) {
	        throw new IllegalArgumentException(
	                "Inversión inexistente"
	        );
	    }

	    if (!inversion.perteneceALaCuenta(cvu)) {
	        throw new IllegalArgumentException(
	                "La inversión no pertenece a la cuenta"
	        );
	    }

	    inversion.precancelar();

	    inversion.devolverDinero();

	    inversion.descontarMontoInvertido(usuario);
	}

	@Override
	public String consultarCvu(String alias) {
	    if (!aliasACvu.containsKey(alias)) {
	        throw new IllegalArgumentException("Alias inexistente");
	    }
	    return aliasACvu.get(alias);
	}

	@Override
	public List<String> consultarHistorialCuenta(String cvu) {

	    Cuenta cuenta = buscarCuenta(cvu);

	    if (cuenta == null) {
	        throw new RuntimeException("Cuenta inexistente");
	    }

	    return cuenta.consultarHistorial();
	}

	@Override
	public List<String> consultarHistorialUsuario(String dniUsuario) {

	    Usuario usuario = buscarUsuario(dniUsuario);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    return usuario.consultarHistorial();
	}

	@Override
	public double obtenerTotalInvertido(String dniUsuario) {

	    Usuario usuario = buscarUsuario(dniUsuario);

	    if (usuario == null) {
	        throw new RuntimeException("Usuario inexistente");
	    }

	    return usuario.consultarTotalInvertido();
	}
	private List<Cuenta> obtenerTodasLasCuentas() {

	    List<Cuenta> lista = new ArrayList<>();

	    for (Usuario usuario : usuarios) {

	    	usuario.aportarCuentaA(lista);	    }

	    return lista;
	}

	@Override
	public List<String> cuentasConMayorVolumen(int cantidadTop) {

	    if (cantidadTop <= 0) {
	        throw new RuntimeException("Cantidad inválida");
	    }

	    List<Cuenta> cuentas = obtenerTodasLasCuentas();

	    cuentas.sort((a, b) -> {

	        if (a.tieneMasVolumenQue(b)) {
	            return -1;
	        }

	        if (b.tieneMasVolumenQue(a)) {
	            return 1;
	        }

	        return 0;
	    });

	    List<String> resultado = new ArrayList<>();

	    int limite = Math.min(cantidadTop, cuentas.size());

	    for (int i = 0; i < limite; i++) {

	        resultado.add(cuentas.get(i).toString());
	    }

	    return resultado;
	}
	@Override
	public String toString() {

	    StringBuilder sb = new StringBuilder();

	    sb.append("=== SISTEMA BILLETERA ===\n\n");

	    sb.append("USUARIOS:\n");

	    for (Usuario usuario : usuarios) {

	        sb.append(usuario).append("\n");

	        List<String> cuentas = usuario.consultarCuentas();

	        for (String cuenta : cuentas) {

	            sb.append("  - ")
	              .append(cuenta)
	              .append("\n");
	        }

	        sb.append("\n");
	    }

	    sb.append("EMPRESAS:\n");

	    for (Empresa empresa : empresas) {

	        sb.append(empresa)
	          .append("\n");
	    }

	    sb.append("\n");

	    sb.append("ACTIVIDADES REGISTRADAS: ")
	      .append(historial.size())
	      .append("\n");

	    return sb.toString();
	}
}