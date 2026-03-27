package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DemoService {
    @Autowired
    private PersonaRepository personaRepository;

    private List<Mensaje> mensajes = new CopyOnWriteArrayList<>();

    // Métodos para Persona
    public List<Persona> getAllPersonas() {
        return personaRepository.findAll();
    }

    public Persona savePersona(Persona persona) {
        return personaRepository.save(persona);
    }

    // Métodos para Mensaje
    public List<Mensaje> getAllMensajes() {
        return mensajes;
    }

    public Mensaje saveMensaje(Mensaje mensaje) {
        mensajes.add(mensaje);
        return mensaje;
    }
}
