package ies.puesto.talleres.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

public class TallerEntity {


    private Long id;

    private String nombre;

    private String categoria;

    private int precioCentimos;

    private int minParticipantes;

    private int maxParticipantes;


    private int duracionMinutos;

    protected TallerEntity() {
    }

    public TallerEntity(String nombre, String categoria, int precioCentimos,
                        int minParticipantes, int maxParticipantes, int duracionMinutos) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioCentimos = precioCentimos;
        this.minParticipantes = minParticipantes;
        this.maxParticipantes = maxParticipantes;
        this.duracionMinutos = duracionMinutos;
    }

    public void actualizarDatos(String nombre, String categoria, int precioCentimos,
                                int minParticipantes, int maxParticipantes, int duracionMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getPrecioCentimos() {
        return precioCentimos;
    }

    public int getMinParticipantes() {
        return minParticipantes;
    }

    public int getMaxParticipantes() {
        return maxParticipantes;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }
}
