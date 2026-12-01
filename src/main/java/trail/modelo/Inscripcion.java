package trail.modelo;

import jakarta.persistence.*;

// La tabla intermedia es una entidad más, porque tiene datos propios
@Entity
@Table(name = "inscripcion")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idinscripcion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    //FetchType.LAZY sirve para que el objeto relacionado no se cargue hasta que lo uses.
    /*
    EJEMPLO
    Inscripcion i = s.find(Inscripcion.class, id);   // consulta solo la inscripción
    int dorsal = i.getDorsal();                      // no hace falta nada más
    String nombre = i.getCarrera().getNombre();      // ahora consulta la carrera
     */
    @JoinColumn(name = "idcarrera")
    private Carrera carrera;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idcorredor")
    private Corredor corredor;

    private int dorsal;

    @Column(name = "tiempo_minutos")//nombre de la BD
    private Integer tiempoMinutos;    // Integer porque int no puede valer null e Integer sí.

    public Inscripcion() { }

    public Inscripcion(Carrera carrera, Corredor corredor, int dorsal) {
        this.carrera = carrera;
        this.corredor = corredor;
        this.dorsal = dorsal;
    }

    public Integer getId() { return id; }
    public Carrera getCarrera() { return carrera; }
    public Corredor getCorredor() { return corredor; }
    public int getDorsal() { return dorsal; }
    public Integer getTiempoMinutos() { return tiempoMinutos; }
    public void setTiempoMinutos(Integer tiempoMinutos) { this.tiempoMinutos = tiempoMinutos; }
}
