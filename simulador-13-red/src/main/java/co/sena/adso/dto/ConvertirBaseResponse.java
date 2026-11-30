package co.sena.adso.dto;

public class ConvertirBaseResponse {

    private String resultado;

    public ConvertirBaseResponse() {
    }

    public ConvertirBaseResponse(String resultado) {
        this.resultado = resultado;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
}
