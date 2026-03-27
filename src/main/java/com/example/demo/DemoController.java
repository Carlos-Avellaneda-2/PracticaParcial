package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DemoController {
    @Autowired
    private DemoService demoService;

    // CRUD Persona (Base de datos)
    @GetMapping("/personas")
    public ResponseEntity<List<Persona>> getAllPersonas() {
        List<Persona> personas = demoService.getAllPersonas();
        return ResponseEntity.ok(personas);
    }

    @PostMapping("/personas")
    public ResponseEntity<?> createPersona(@RequestBody Persona persona) {
        if (persona.getNombre() == null || persona.getEmail() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Nombre y email son obligatorios");
        }
        Persona saved = demoService.savePersona(persona);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // CRUD Mensaje (En memoria)
    @GetMapping("/mensajes")
    public ResponseEntity<List<Mensaje>> getAllMensajes() {
        return ResponseEntity.ok(demoService.getAllMensajes());
    }

    @PostMapping("/mensajes")
    public ResponseEntity<?> createMensaje(@RequestBody Mensaje mensaje) {
        if (mensaje.getTexto() == null || mensaje.getTexto().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El texto del mensaje es obligatorio");
        }
        Mensaje saved = demoService.saveMensaje(mensaje);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
