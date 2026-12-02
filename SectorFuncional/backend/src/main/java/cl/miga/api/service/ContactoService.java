package cl.miga.api.service;

import cl.miga.api.dto.ContactoRequest;
import cl.miga.api.exception.RecursoNoEncontradoException;
import cl.miga.api.exception.ReglaNegocioException;
import cl.miga.api.model.MensajeContacto;
import cl.miga.api.repository.MensajeContactoRepository;
import cl.miga.api.util.CorreoValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactoService {

    private final MensajeContactoRepository repo;

    public MensajeContacto enviar(ContactoRequest req) {
        if (req.correo() != null && !req.correo().isBlank() && !CorreoValidator.esValido(req.correo()))
            throw new ReglaNegocioException("Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com");
        return repo.save(MensajeContacto.builder()
                .nombre(req.nombre().trim()).correo(req.correo()).comentario(req.comentario().trim()).build());
    }

    public List<MensajeContacto> listar() { return repo.findAllByOrderByFechaDesc(); }

    public MensajeContacto marcarLeido(Long id) {
        MensajeContacto m = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no existe"));
        m.setLeido(true);
        return repo.save(m);
    }
}
