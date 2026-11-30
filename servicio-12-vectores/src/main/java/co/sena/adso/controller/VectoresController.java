package co.sena.adso.controller;

import co.sena.adso.dto.NormaRequest;
import co.sena.adso.dto.NormaResponse;
import co.sena.adso.dto.ProductoPuntoRequest;
import co.sena.adso.dto.ProductoPuntoResponse;
import co.sena.adso.service.VectoresService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vectores")
public class VectoresController {

    private final VectoresService vectoresService;

    public VectoresController(VectoresService vectoresService) {
        this.vectoresService = vectoresService;
    }

    @PostMapping("/producto-punto")
    public ResponseEntity<ProductoPuntoResponse> productoPunto(@RequestBody(required = false) ProductoPuntoRequest request) {
        return ResponseEntity.ok(vectoresService.calcularProductoPunto(request));
    }

    @PostMapping("/norma")
    public ResponseEntity<NormaResponse> norma(@RequestBody(required = false) NormaRequest request) {
        return ResponseEntity.ok(vectoresService.calcularNorma(request));
    }
}
