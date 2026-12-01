package trail.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carrera")
public class Carrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcarrera")
    private Integer id;

    private String nombre;

    @Column(name = "distancia_km")
    private int distanciaKm;

    private LocalDate fecha;

    // 1:N -> este es el lado propietario (tiene la clave ajena)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idorganizador")
    private Organizador organizador;

    // N:M -> en realidad es un 1:N hacia la entidad intermedia
    @OneToMany(mappedBy = "carrera", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Inscripcion> inscripciones = new ArrayList<>();

    public Carrera() { }

    public Carrera(String nombre, int distanciaKm, LocalDate fecha) {
        this.nombre = nombre;
        this.distanciaKm = distanciaKm;
        this.fecha = fecha;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public int getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(int distanciaKm) { this.distanciaKm = distanciaKm; }
    public LocalDate getFecha() { return fecha; }
    public Organizador getOrganizador() { return organizador; }
    public void setOrganizador(Organizador organizador) { this.organizador = organizador; }
    public List<Inscripcion> getInscripciones() { return inscripciones; }
}
