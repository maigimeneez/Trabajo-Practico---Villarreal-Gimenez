package tpbilletera;

import java.util.ArrayList;
import java.util.List;

public class CuentaCorporativa extends Cuenta {

    private String cuit;

    private List<Usuario> autorizados;

    public CuentaCorporativa(String cvu,String alias,Usuario titular,String cuit) {

        super(cvu, alias, titular);

        if (cuit == null || cuit.isEmpty()) {
            throw new RuntimeException("CUIT inválido");
        }

        this.cuit = cuit;

        autorizados = new ArrayList<>();

        autorizados.add(titular);
    }

    public void agregarAutorizado(Usuario usuario) {

        autorizados.add(usuario);
    }

    public boolean usuarioAutorizado(Usuario usuario) {

        return autorizados.contains(usuario);
    }
    public boolean estaDniAutorizado(String dni) {
        for (Usuario u : autorizados) {
            if (u.sosElUsuario(dni)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {

        return "Corporativa: " + alias + " (" + cvu + ")";
    }
}
