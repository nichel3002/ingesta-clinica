package ec.ucacue.ingestaclinica;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mediciones")
public class IngestaController {

    private static final Logger log = LoggerFactory.getLogger(IngestaController.class);

    private final List<LecturaDTO> almacen = new ArrayList<>();

    @PostMapping
    public ResponseEntity<Map<String, Object>> recibir(@RequestBody LecturaDTO lectura) {
        almacen.add(lectura);
        String host = obtenerHost();
        log.info("Lectura recibida en host={} paciente={} tipo={} valor={} {}",
                host, lectura.idPaciente(), lectura.tipoMedicion(), lectura.valor(), lectura.unidad());
        return ResponseEntity.ok(Map.of(
                "estado", "registrado",
                "total", almacen.size(),
                "host", host
        ));
    }

    @GetMapping
    public List<LecturaDTO> listar() {
        return almacen;
    }

    private String obtenerHost() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException ex) {
            return "host-desconocido";
        }
    }
}
