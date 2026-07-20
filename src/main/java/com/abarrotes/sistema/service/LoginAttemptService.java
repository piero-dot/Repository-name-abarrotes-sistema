package com.abarrotes.sistema.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAXIMO_INTENTOS = 5;
    private static final Duration BLOQUEO = Duration.ofMinutes(5);
    private final Map<String, EstadoIntento> intentos = new ConcurrentHashMap<>();

    public boolean estaBloqueado(String clave) {
        EstadoIntento estado = intentos.get(clave);
        if (estado == null || estado.bloqueadoHasta == null) {
            return false;
        }
        if (Instant.now().isAfter(estado.bloqueadoHasta)) {
            intentos.remove(clave);
            return false;
        }
        return true;
    }

    public void registrarFallo(String clave) {
        intentos.compute(clave, (k, estado) -> {
            EstadoIntento actual = estado == null ? new EstadoIntento() : estado;
            actual.fallos++;
            if (actual.fallos >= MAXIMO_INTENTOS) {
                actual.bloqueadoHasta = Instant.now().plus(BLOQUEO);
            }
            return actual;
        });
    }

    public void registrarExito(String clave) {
        intentos.remove(clave);
    }

    private static class EstadoIntento {
        private int fallos;
        private Instant bloqueadoHasta;
    }
}
