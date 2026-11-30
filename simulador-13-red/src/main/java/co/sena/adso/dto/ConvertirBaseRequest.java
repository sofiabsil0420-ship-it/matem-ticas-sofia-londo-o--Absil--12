package co.sena.adso.dto;

public class ConvertirBaseRequest {

    private String valor;
    private long origen;
    private long destino;

    public ConvertirBaseRequest() {
    }

    public ConvertirBaseRequest(String valor, long origen, long destino) {
        this.valor = valor;
        this.origen = origen;
        this.destino = destino;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public long getOrigen() {
        return origen;
    }

    public void setOrigen(long origen) {
        this.origen = origen;
    }

    public long getDestino() {
        return destino;
    }

    public void setDestino(long destino) {
        this.destino = destino;
    }
}
