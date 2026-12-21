package com.petsalud.backendpetsalud.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** Reloj controlable para probar reglas dependientes del tiempo sin esperas reales. */
public class RelojMutable extends Clock {

    private Instant instante;
    private final ZoneId zona;

    public RelojMutable(Instant inicio, ZoneId zona) {
        this.instante = inicio;
        this.zona = zona;
    }

    public void avanzar(Duration duracion) {
        instante = instante.plus(duracion);
    }

    @Override
    public ZoneId getZone() {
        return zona;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new RelojMutable(instante, zone);
    }

    @Override
    public Instant instant() {
        return instante;
    }
}
