package co.sena.adso.service;

import co.sena.adso.client.ProveedorBasesClient;
import co.sena.adso.dto.SimuladorRedRequest;
import co.sena.adso.dto.SimuladorRedResponse;
import co.sena.adso.exception.SolicitudInvalidaException;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Service
public class SimuladorRedService {

    private static final BigInteger MAX_OCTETO = BigInteger.valueOf(255);
    private final ProveedorBasesClient proveedorBasesClient;

    public SimuladorRedService(ProveedorBasesClient proveedorBasesClient) {
        this.proveedorBasesClient = proveedorBasesClient;
    }

    public SimuladorRedResponse simular(SimuladorRedRequest request) {
        if (request == null || request.getIp() == null) {
            throw new SolicitudInvalidaException("El campo 'ip' es obligatorio.");
        }

        String ip = request.getIp();
        String[] partes = ip.split("\\.", -1);

        if (partes.length != 4) {
            throw new SolicitudInvalidaException("La dirección IP debe tener exactamente 4 partes separadas por punto.");
        }

        for (String parte : partes) {
            if (parte.isEmpty()) {
                throw new SolicitudInvalidaException("Ninguna parte de la dirección IP puede estar vacía.");
            }
            if (parte.matches("\\d+")) {
                BigInteger valorNumerico = new BigInteger(parte);
                if (valorNumerico.compareTo(MAX_OCTETO) > 0) {
                    throw new SolicitudInvalidaException("Cada octeto numérico de la dirección IP no puede ser mayor que 255.");
                }
            }
        }

        List<String> octetosBinarios = new ArrayList<>(4);
        List<String> octetosHexadecimales = new ArrayList<>(4);

        for (String octeto : partes) {
            String binario = proveedorBasesClient.convertir(octeto, 10L, 2L);
            String hexadecimal = proveedorBasesClient.convertir(octeto, 10L, 16L);

            octetosBinarios.add(completarConCerosIzquierda(binario, 8));
            octetosHexadecimales.add(completarConCerosIzquierda(hexadecimal, 2));
        }

        return new SimuladorRedResponse(
                String.join(".", octetosBinarios),
                String.join(".", octetosHexadecimales)
        );
    }

    private String completarConCerosIzquierda(String texto, int longitudObjetivo) {
        if (texto.length() >= longitudObjetivo) {
            return texto;
        }
        return "0".repeat(longitudObjetivo - texto.length()) + texto;
    }
}
