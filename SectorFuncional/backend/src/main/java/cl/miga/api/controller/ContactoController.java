package cl.miga.api.controller;

import cl.miga.api.dto.ContactoRequest;
import cl.miga.api.model.MensajeContacto;
import cl.miga.api.service.ContactoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contacto")
@RequiredArgsConstructor
@Tag(name = "Contacto")
public class ContactoController {

    private final ContactoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeContacto enviar(@Valid @RequestBody ContactoRequest req) { return service.enviar(req); }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<MensajeContacto> listar() { return service.listar(); }

    @PatchMapping("/{id}/leido")
    @PreAuthorize("hasRole('ADMIN')")
    public MensajeContacto marcarLeido(@PathVariable Long id) { return service.marcarLeido(id); }
}
