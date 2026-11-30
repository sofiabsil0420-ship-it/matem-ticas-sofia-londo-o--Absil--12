package co.sena.adso.service;

import co.sena.adso.dto.NormaRequest;
import co.sena.adso.dto.NormaResponse;
import co.sena.adso.dto.ProductoPuntoRequest;
import co.sena.adso.dto.ProductoPuntoResponse;
import co.sena.adso.exception.ReglaNegocioException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class VectoresService {

    private static final int MIN_COMPONENTES = 1;
    private static final int MAX_COMPONENTES = 100;
    private static final int ESCALA_RESULTADO = 4;

    public ProductoPuntoResponse calcularProductoPunto(ProductoPuntoRequest request) {
        if (request == null || request.getA() == null || request.getB() == null) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "Los vectores 'a' y 'b' son obligatorios."
            );
        }

        List<BigDecimal> a = request.getA();
        List<BigDecimal> b = request.getB();

        if (contieneNulos(a) || contieneNulos(b)) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "Los componentes de los vectores no pueden ser nulos."
            );
        }

        if (a.size() < MIN_COMPONENTES || a.size() > MAX_COMPONENTES
                || b.size() < MIN_COMPONENTES || b.size() > MAX_COMPONENTES) {
            throw new ReglaNegocioException(
                    "LONGITUD_INVALIDA",
                    "Cada vector debe tener entre 1 y 100 componentes."
            );
        }

        if (a.size() != b.size()) {
            throw new ReglaNegocioException(
                    "LONGITUD_DISTINTA",
                    "Los vectores 'a' y 'b' deben tener la misma longitud."
            );
        }

        BigDecimal suma = BigDecimal.ZERO;
        for (int i = 0; i < a.size(); i++) {
            BigDecimal producto = a.get(i).multiply(b.get(i));
            suma = suma.add(producto);
        }

        BigDecimal resultado = suma.setScale(ESCALA_RESULTADO, RoundingMode.HALF_UP);
        return new ProductoPuntoResponse(resultado);
    }

    public NormaResponse calcularNorma(NormaRequest request) {
        if (request == null || request.getVector() == null) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "El campo 'vector' es obligatorio."
            );
        }

        List<BigDecimal> vector = request.getVector();

        if (contieneNulos(vector)) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "Los componentes del vector no pueden ser nulos."
            );
        }

        if (vector.size() < MIN_COMPONENTES || vector.size() > MAX_COMPONENTES) {
            throw new ReglaNegocioException(
                    "LONGITUD_INVALIDA",
                    "El vector debe tener entre 1 y 100 componentes."
            );
        }

        BigDecimal sumaCuadrados = BigDecimal.ZERO;
        for (BigDecimal componente : vector) {
            sumaCuadrados = sumaCuadrados.add(componente.multiply(componente));
        }

        BigDecimal raiz = sumaCuadrados.sqrt(MathContext.DECIMAL128);
        BigDecimal norma = raiz.setScale(ESCALA_RESULTADO, RoundingMode.HALF_UP);
        return new NormaResponse(norma);
    }

    private boolean contieneNulos(List<BigDecimal> lista) {
        for (BigDecimal elemento : lista) {
            if (elemento == null) {
                return true;
            }
        }
        return false;
    }
}
