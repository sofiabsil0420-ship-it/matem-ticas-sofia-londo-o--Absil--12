package co.sena.adso.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VectoresControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void productoPunto_ejemploContrato_retorna12() throws Exception {
        String json = """
                {
                  "a": [1, 2, 3],
                  "b": [4, -5, 6]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        BigDecimal resultado = root.get("resultado").decimalValue();
        assertEquals(0, resultado.compareTo(new BigDecimal("12.0")));
        assertFalse(root.has("compatibilidad"), "La respuesta solo debe contener los campos del esquema");
    }

    @Test
    void productoPunto_redondeoHalfUpJustoEnLaMitad_redondeaHaciaArribaA4Decimales() throws Exception {
        // 0.0005 * 0.1 + 1 * 1 = 1.00005 -> con HALF_UP a 4 decimales debe ser 1.0001
        String json = """
                {
                  "a": [0.0005, 1],
                  "b": [0.1, 1]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        BigDecimal resultado = root.get("resultado").decimalValue();
        assertEquals(0, resultado.compareTo(new BigDecimal("1.0001")));
    }

    @Test
    void productoPunto_casoLimiteUnElementoCeroYNegativo_calculaCorrectamente() throws Exception {
        String jsonNegativo = """
                {
                  "a": [-3.5],
                  "b": [2]
                }
                """;

        MvcResult resNeg = mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonNegativo))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal valNeg = objectMapper.readTree(resNeg.getResponse().getContentAsString())
                .get("resultado").decimalValue();
        assertEquals(0, valNeg.compareTo(new BigDecimal("-7.0")));

        String jsonCero = """
                {
                  "a": [0],
                  "b": [999.99]
                }
                """;

        MvcResult resCero = mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCero))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal valCero = objectMapper.readTree(resCero.getResponse().getContentAsString())
                .get("resultado").decimalValue();
        assertEquals(0, valCero.compareTo(BigDecimal.ZERO));
    }

    @Test
    void productoPunto_casoLimiteMaximo100Componentes_calculaCorrectamente() throws Exception {
        Map<String, Object> body = Map.of(
                "a", Collections.nCopies(100, new BigDecimal("2")),
                "b", Collections.nCopies(100, new BigDecimal("3"))
        );

        MvcResult result = mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal resultado = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("resultado").decimalValue();
        assertEquals(0, resultado.compareTo(new BigDecimal("600")));
    }

    @Test
    void productoPunto_vectorVacio_retorna400LongitudInvalida() throws Exception {
        String json = """
                {
                  "a": [],
                  "b": [1]
                }
                """;

        mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("LONGITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void productoPunto_masDe100Componentes_retorna400LongitudInvalida() throws Exception {
        Map<String, Object> body = Map.of(
                "a", Collections.nCopies(101, BigDecimal.ONE),
                "b", Collections.nCopies(101, BigDecimal.ONE)
        );

        mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("LONGITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void productoPunto_longitudesDiferentes_retorna400LongitudDistinta() throws Exception {
        String json = """
                {
                  "a": [1, 2],
                  "b": [1, 2, 3]
                }
                """;

        mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("LONGITUD_DISTINTA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void productoPunto_faltaCampoOTipoIncorrecto_retorna400SolicitudInvalida() throws Exception {
        String jsonSinB = """
                {
                  "a": [1, 2, 3]
                }
                """;

        mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonSinB))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        String jsonTipoInvalido = """
                {
                  "a": ["texto", 2],
                  "b": [1, 2]
                }
                """;

        mockMvc.perform(post("/api/vectores/producto-punto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTipoInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void norma_ejemploContrato_retorna5() throws Exception {
        String json = """
                {
                  "vector": [3, 4]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        BigDecimal norma = root.get("norma").decimalValue();
        assertEquals(0, norma.compareTo(new BigDecimal("5.0")));
        assertTrue(root.size() == 1 && root.has("norma"));
    }

    @Test
    void norma_redondeoHalfUpEnLaMitadY4Decimales_calculaCorrectamente() throws Exception {
        // Un vector de un solo elemento [1.00005] tiene norma = sqrt(1.00005^2) = 1.00005 -> HALF_UP a 4 decimales = 1.0001
        String jsonMitad = """
                {
                  "vector": [1.00005]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMitad))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal norma = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("norma").decimalValue();
        assertEquals(0, norma.compareTo(new BigDecimal("1.0001")));

        // Raiz no exacta: [1, 1] -> sqrt(2) = 1.41421356... -> 1.4142
        String jsonRaiz2 = """
                {
                  "vector": [1, 1]
                }
                """;

        MvcResult resRaiz2 = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRaiz2))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal normaRaiz2 = objectMapper.readTree(resRaiz2.getResponse().getContentAsString())
                .get("norma").decimalValue();
        assertEquals(0, normaRaiz2.compareTo(new BigDecimal("1.4142")));
    }

    @Test
    void norma_casosLimiteUnElementoNegativoCeroY100Componentes_calculaCorrectamente() throws Exception {
        String jsonNegativo = """
                {
                  "vector": [-7]
                }
                """;

        MvcResult resNeg = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonNegativo))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal normaNeg = objectMapper.readTree(resNeg.getResponse().getContentAsString())
                .get("norma").decimalValue();
        assertEquals(0, normaNeg.compareTo(new BigDecimal("7.0")));

        String jsonCero = """
                {
                  "vector": [0]
                }
                """;

        MvcResult resCero = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCero))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal normaCero = objectMapper.readTree(resCero.getResponse().getContentAsString())
                .get("norma").decimalValue();
        assertEquals(0, normaCero.compareTo(BigDecimal.ZERO));

        // 100 componentes iguales a 1 -> sqrt(100) = 10
        Map<String, Object> body100 = Map.of("vector", Collections.nCopies(100, BigDecimal.ONE));
        MvcResult res100 = mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body100)))
                .andExpect(status().isOk())
                .andReturn();

        BigDecimal norma100 = objectMapper.readTree(res100.getResponse().getContentAsString())
                .get("norma").decimalValue();
        assertEquals(0, norma100.compareTo(new BigDecimal("10.0")));
    }

    @Test
    void norma_vectorVacioOMasDe100_retorna400LongitudInvalida() throws Exception {
        String jsonVacio = """
                {
                  "vector": []
                }
                """;

        mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVacio))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("LONGITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        Map<String, Object> body101 = Map.of("vector", Collections.nCopies(101, BigDecimal.ONE));
        mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("LONGITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void norma_faltaCampoOTipoIncorrecto_retorna400SolicitudInvalida() throws Exception {
        mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        mockMvc.perform(post("/api/vectores/norma")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vector\": [\"invalido\"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }
}
