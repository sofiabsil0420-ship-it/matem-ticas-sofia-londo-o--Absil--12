package co.sena.adso.client;

import co.sena.adso.dto.ConvertirBaseRequest;
import co.sena.adso.dto.ConvertirBaseResponse;
import co.sena.adso.dto.ErrorResponse;
import co.sena.adso.exception.DatosRechazadosException;
import co.sena.adso.exception.ProveedorNoDisponibleException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ProveedorBasesClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ProveedorBasesClient(RestClient proveedorRestClient, ObjectMapper objectMapper) {
        this.restClient = proveedorRestClient;
        this.objectMapper = objectMapper;
    }

    public String convertir(String valor, long origen, long destino) {
        ConvertirBaseRequest solicitud = new ConvertirBaseRequest(valor, origen, destino);
        try {
            ConvertirBaseResponse respuesta = restClient.post()
                    .uri("/api/bases/convertir")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(solicitud)
                    .retrieve()
                    .body(ConvertirBaseResponse.class);

            if (respuesta == null || respuesta.getResultado() == null) {
                throw new ProveedorNoDisponibleException("El servicio de matemáticas devolvió una respuesta vacía.");
            }
            return respuesta.getResultado();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 400) {
                String mensajeProveedor = extraerMensajeError(ex.getResponseBodyAsString());
                throw new DatosRechazadosException(mensajeProveedor);
            }
            throw new ProveedorNoDisponibleException("El servicio de matemáticas no respondió.", ex);
        } catch (RestClientException ex) {
            throw new ProveedorNoDisponibleException("El servicio de matemáticas no respondió.", ex);
        }
    }

    private String extraerMensajeError(String cuerpoRespuesta) {
        if (cuerpoRespuesta == null || cuerpoRespuesta.isBlank()) {
            return "El proveedor rechazó los datos.";
        }
        try {
            ErrorResponse error = objectMapper.readValue(cuerpoRespuesta, ErrorResponse.class);
            if (error != null && error.getMensaje() != null && !error.getMensaje().isBlank()) {
                return error.getMensaje();
            }
        } catch (Exception ignored) {
        }
        return cuerpoRespuesta;
    }
}
