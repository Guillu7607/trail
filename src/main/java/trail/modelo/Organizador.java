package trail.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "organizador")
public class Organizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idorganizador")
    private Integer id;

    private String nombre;
    private String telefono;

    // Lado inverso del 1:N. Sin cascade: borrar un organizador NO borra sus carreras
    @OneToMany(mappedBy = "organizador")
    private List<Carrera> carreras = new ArrayList<>();

    public Organizador() { }

    public Organizador(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    // Mantiene sincronizados los dos lados de la relación
    public void addCarrera(Carrera carrera) {
        carreras.add(carrera);
        carrera.setOrganizador(this);
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public List<Carrera> getCarreras() { return carreras; }
}
