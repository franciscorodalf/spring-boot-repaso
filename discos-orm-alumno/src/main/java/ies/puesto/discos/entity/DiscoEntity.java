package ies.puesto.discos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "discos")
public class DiscoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idDisco;

    @Column(name = "titulo")

    private String tituloDisco;

    @Column(name = "artista")
    private String artistaDisco;

    @Column(name = "genero")
    private String generoDisco;

    @Column(name = "anio_publicacion")
    private int anioDisco;

    @Column(name = "precio_centimos")
    private int precioDisco;

    @Column(name = "num_canciones")
    private int cancionesDisco;

    public DiscoEntity() {
    }

    public DiscoEntity(Long idDisco, String tituloDisco, String artistaDisco, String generoDisco, int anioDisco,
            int precioDisco, int cancionesDisco) {
        this.idDisco = idDisco;
        this.tituloDisco = tituloDisco;
        this.artistaDisco = artistaDisco;
        this.generoDisco = generoDisco;
        this.anioDisco = anioDisco;
        this.precioDisco = precioDisco;
        this.cancionesDisco = cancionesDisco;
    }

    public Long getIdDisco() {
        return idDisco;
    }

    public String getTituloDisco() {
        return tituloDisco;
    }

    public String getArtistaDisco() {
        return artistaDisco;
    }

    public String getGeneroDisco() {
        return generoDisco;
    }

    public int getAnioDisco() {
        return anioDisco;
    }

    public int getPrecioDisco() {
        return precioDisco;
    }

    public int getCancionesDisco() {
        return cancionesDisco;
    }

    public void setIdDisco(Long idDisco) {
        this.idDisco = idDisco;
    }

    public void setTituloDisco(String tituloDisco) {
        this.tituloDisco = tituloDisco;
    }

    public void setArtistaDisco(String artistaDisco) {
        this.artistaDisco = artistaDisco;
    }

    public void setGeneroDisco(String generoDisco) {
        this.generoDisco = generoDisco;
    }

    public void setAnioDisco(int anioDisco) {
        this.anioDisco = anioDisco;
    }

    public void setPrecioDisco(int precioDisco) {
        this.precioDisco = precioDisco;
    }

    public void setCancionesDisco(int cancionesDisco) {
        this.cancionesDisco = cancionesDisco;
    }

}
