package cl.miga.api.controller;

import cl.miga.api.dto.ReporteResponse;
import cl.miga.api.service.ReporteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes")
public class ReporteController {

    private final ReporteService service;

    @GetMapping("/resumen")
    @PreAuthorize("hasRole('ADMIN')")
    public ReporteResponse resumen() { return service.resumen(); }
}
