package com.syncchat.consenso.controlador;

import com.syncchat.consenso.modelo.FilaComparacion;
import com.syncchat.consenso.modelo.ResultadoEleccion;
import com.syncchat.consenso.modelo.ResultadoRonda;
import com.syncchat.consenso.servicio.GraficoConsenso;
import com.syncchat.consenso.servicio.ServicioConsenso;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consenso")
public class ConsensoControlador {

    private final ServicioConsenso servicio;

    public ConsensoControlador(ServicioConsenso servicio) {
        this.servicio = servicio;
    }

    public record Configuracion(int nodos, List<Integer> bizantinos) {}

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        return servicio.estado();
    }

    @PostMapping("/configurar")
    public Map<String, Object> configurar(@RequestBody Configuracion config) {
        return servicio.configurar(config.nodos(), config.bizantinos() == null ? List.of() : config.bizantinos());
    }

    @PostMapping("/nodos/{id}/estado")
    public Map<String, Object> cambiarEstado(@PathVariable int id, @RequestParam boolean activo) {
        return servicio.cambiarEstado(id, activo);
    }

    @PostMapping("/eleccion")
    public ResultadoEleccion eleccion(@RequestParam(defaultValue = "1") int iniciador) {
        return servicio.elegirCoordinador(iniciador);
    }

    @PostMapping("/rondas")
    public List<ResultadoRonda> rondas(@RequestParam(defaultValue = "5") int cantidad,
                                       @RequestParam(defaultValue = "11") long semilla) {
        return servicio.ejecutarRondas(cantidad, semilla);
    }

    @GetMapping("/comparacion")
    public List<FilaComparacion> comparacion(@RequestParam(defaultValue = "20") int rondas,
                                             @RequestParam(defaultValue = "11") long semilla) {
        return servicio.comparar(rondas, semilla);
    }

    @GetMapping(value = "/grafico", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] grafico(@RequestParam(defaultValue = "20") int rondas,
                          @RequestParam(defaultValue = "11") long semilla) throws IOException {
        return GraficoConsenso.crear(servicio.comparar(rondas, semilla));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, Object>> error(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("status", 400, "mensaje", ex.getMessage()));
    }
}
