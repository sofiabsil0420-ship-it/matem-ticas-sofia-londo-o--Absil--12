package co.sena.adso.exception;

public class DatosRechazadosException extends RuntimeException {

    public DatosRechazadosException(String mensajeProveedor) {
        super(mensajeProveedor);
    }
}
