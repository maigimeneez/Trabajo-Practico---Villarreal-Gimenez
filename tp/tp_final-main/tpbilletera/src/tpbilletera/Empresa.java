package tpbilletera;

import java.util.ArrayList;
import java.util.List;

public class Empresa {

    private String cuit;

    private String nombreFantasia;
    
    private List<String> autorizados;

    public Empresa(String cuit,
                   String nombreFantasia,
                   String telefono,
                   String email,
                   String nombreContacto) {

        this.cuit = cuit;
        this.nombreFantasia = nombreFantasia;
        autorizados = new ArrayList<>();
    }

    public boolean sosLaEmpresa(String cuit) {

        return this.cuit.equals(cuit);
    }
    public void agregarAutorizado(String dni) {

        if (autorizados.contains(dni)) {
            throw new RuntimeException("Autorizado ya existente");
        }

        autorizados.add(dni);
    }
    public boolean estaAutorizado(String dni) {

        return autorizados.contains(dni);
    }
    
    @Override
    public String toString() {

        return nombreFantasia + " - " + cuit;
    }
}
