package ies.puesto.juegos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "juegos")
public class JuegoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idFila;

    @Column(name = "nombre")
    private String nombreFila;

    @Column(name = "precio_centimos")
    private int precioFila;

    @Column(name = "min_jugadores")
    private int minJugadoresFila;

    @Column(name = "max_jugadores")
    private int maxJugadoresFila;

    @Column(name = "duracion_minutos")
    private int duracionFila;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private CategoriaEntity categoriaFila;

    protected JuegoEntity() {
    }

    public JuegoEntity(
            Long idFila,
            String nombreFila,
            int precioFila,
            int minJugadoresFila,
            int maxJugadoresFila,
            int duracionFila,
            CategoriaEntity categoriaFila) {
        this.idFila = idFila;
        this.nombreFila = nombreFila;
        this.precioFila = precioFila;
        this.minJugadoresFila = minJugadoresFila;
        this.maxJugadoresFila = maxJugadoresFila;
        this.duracionFila = duracionFila;
        this.categoriaFila = categoriaFila;
    }

    public Long getIdFila() {
        return idFila;
    }

    public String getNombreFila() {
        return nombreFila;
    }

    public int getPrecioFila() {
        return precioFila;
    }

    public int getMinJugadoresFila() {
        return minJugadoresFila;
    }

    public int getMaxJugadoresFila() {
        return maxJugadoresFila;
    }

    public int getDuracionFila() {
        return duracionFila;
    }

    public CategoriaEntity getCategoriaFila() {
        return categoriaFila;
    }
}
