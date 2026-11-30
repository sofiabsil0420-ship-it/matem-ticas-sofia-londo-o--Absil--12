package co.sena.adso.dto;

import java.math.BigDecimal;

public class NormaResponse {

    private BigDecimal norma;

    public NormaResponse() {
    }

    public NormaResponse(BigDecimal norma) {
        this.norma = norma;
    }

    public BigDecimal getNorma() {
        return norma;
    }

    public void setNorma(BigDecimal norma) {
        this.norma = norma;
    }
}
