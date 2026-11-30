package co.sena.adso.dto;

import java.math.BigDecimal;

public class ProductoPuntoResponse {

    private BigDecimal resultado;

    public ProductoPuntoResponse() {
    }

    public ProductoPuntoResponse(BigDecimal resultado) {
        this.resultado = resultado;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public void setResultado(BigDecimal resultado) {
        this.resultado = resultado;
    }
}
