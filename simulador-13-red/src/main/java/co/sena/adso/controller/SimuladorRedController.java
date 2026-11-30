package co.sena.adso.controller;

import co.sena.adso.dto.SimuladorRedRequest;
import co.sena.adso.dto.SimuladorRedResponse;
import co.sena.adso.service.SimuladorRedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulador")
public class SimuladorRedController {

    private final SimuladorRedService simuladorRedService;

    public SimuladorRedController(SimuladorRedService simuladorRedService) {
        this.simuladorRedService = simuladorRedService;
    }

    @PostMapping("/red")
    public ResponseEntity<SimuladorRedResponse> simular(@RequestBody(required = false) SimuladorRedRequest request) {
        return ResponseEntity.ok(simuladorRedService.simular(request));
    }
}
