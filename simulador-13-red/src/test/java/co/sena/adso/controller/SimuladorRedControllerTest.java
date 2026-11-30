package co.sena.adso.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class SimuladorRedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer mockServer;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockServer.reset();
    }

    @Test
    void simular_casoExitoso_retornaRespuestaCompletaConCerosALaIzquierda() throws Exception {
        expectConvertir("192", 10, 2, "11000000");
        expectConvertir("192", 10, 16, "C0");
        expectConvertir("168", 10, 2, "10101000");
        expectConvertir("168", 10, 16, "A8");
        expectConvertir("1", 10, 2, "1");
        expectConvertir("1", 10, 16, "1");
        expectConvertir("10", 10, 2, "1010");
        expectConvertir("10", 10, 16, "A");

        String json = """
                {
                  "ip": "192.168.1.10"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.binario").value("11000000.10101000.00000001.00001010"))
                .andExpect(jsonPath("$.hexadecimal").value("C0.A8.01.0A"))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertFalse(root.has("modoTolerante"), "La respuesta solo debe contener los campos del esquema");
        mockServer.verify();
    }

    @Test
    void simular_validacionDatosInvalidos_retorna400YNoLlamaAlProveedor() throws Exception {
        // 1. Menos de 4 partes
        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"192.168.1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // 2. Parte vacía
        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"192..1.10\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // 3. Octeto numérico mayor que 255
        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"256.168.1.10\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // 4. Falta campo ip
        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Verifica que el proveedor simulado no recibió ninguna llamada
        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde400_retorna422ConMensajeDelProveedor() throws Exception {
        String errorProveedor = """
                {
                  "codigo": "DIGITO_INVALIDO",
                  "mensaje": "El valor tiene dígitos que no existen en la base de origen."
                }
                """;

        mockServer.expect(requestTo("http://localhost:8080/api/bases/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(errorProveedor));

        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"192.168.XX.10\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("DATOS_RECHAZADOS"))
                .andExpect(jsonPath("$.mensaje").value("El valor tiene dígitos que no existen en la base de origen."));

        mockServer.verify();
    }

    @Test
    void simular_proveedorResponde500ONoResponde_retorna503ProveedorNoDisponible() throws Exception {
        // Caso 1: Proveedor responde 500
        mockServer.expect(requestTo("http://localhost:8080/api/bases/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"192.168.1.10\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        mockServer.verify();
        mockServer.reset();

        // Caso 2: Proveedor no responde / timeout
        mockServer.expect(requestTo("http://localhost:8080/api/bases/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        mockMvc.perform(post("/api/simulador/red")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ip\": \"192.168.1.10\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        mockServer.verify();
    }

    private void expectConvertir(String valor, int origen, int destino, String resultado) {
        String expectedRequest = String.format("{\"valor\":\"%s\",\"origen\":%d,\"destino\":%d}", valor, origen, destino);
        String responseBody = String.format("{\"resultado\":\"%s\"}", resultado);

        mockServer.expect(requestTo("http://localhost:8080/api/bases/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(expectedRequest))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));
    }
}
