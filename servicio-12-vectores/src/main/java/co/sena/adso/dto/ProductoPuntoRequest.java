package co.sena.adso.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductoPuntoRequest {

    private List<BigDecimal> a;
    private List<BigDecimal> b;

    public ProductoPuntoRequest() {
    }

    public ProductoPuntoRequest(List<BigDecimal> a, List<BigDecimal> b) {
        this.a = a;
        this.b = b;
    }

    public List<BigDecimal> getA() {
        return a;
    }

    public void setA(List<BigDecimal> a) {
        this.a = a;
    }

    public List<BigDecimal> getB() {
        return b;
    }

    public void setB(List<BigDecimal> b) {
        this.b = b;
    }
}
