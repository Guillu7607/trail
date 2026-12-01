package trail.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "corredor")
public class Corredor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcorredor")
    private Integer id;

    private String nombre;
    private String telefono;

    @OneToMany(mappedBy = "corredor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Inscripcion> inscripciones = new ArrayList<>();

    public Corredor() { }

    public Corredor(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public List<Inscripcion> getInscripciones() { return inscripciones; }
}
