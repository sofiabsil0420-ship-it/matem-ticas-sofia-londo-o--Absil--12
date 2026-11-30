package co.sena.adso.dto;

import java.math.BigDecimal;
import java.util.List;

public class NormaRequest {

    private List<BigDecimal> vector;

    public NormaRequest() {
    }

    public NormaRequest(List<BigDecimal> vector) {
        this.vector = vector;
    }

    public List<BigDecimal> getVector() {
        return vector;
    }

    public void setVector(List<BigDecimal> vector) {
        this.vector = vector;
    }
}
