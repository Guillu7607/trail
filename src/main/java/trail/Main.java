package trail;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import trail.modelo.*;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        try (SessionFactory sf = new Configuration().configure().buildSessionFactory()) {

            // Id generados, para volver a buscar los objetos en otras sesiones
            int idOrg;
            int idCarrera;
            int idAna;
            int idLuis;
            int idInscripcionAna;
            int idInscripcionLuis;

            titulo("1. CREATE: organizador y carrera (1:N)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Organizador org = new Organizador("Marta Ruiz", "600111222");
                Carrera carrera = new Carrera("Trail del Pico Alto", 21, LocalDate.of(2027, 5, 16));
                org.addCarrera(carrera);
                s.persist(org);       // primero el padre
                s.persist(carrera);   // no hay cascade: se guarda aparte
                /*
                persist le dice a Hibernate: "guarda este objeto nuevo en la base de datos".

                s.persist(org); primero el padre

                La tabla carrera tiene la clave ajena idorganizador:

                org es el padre: no depende de nadie.
                carrera es el hijo: necesita el id de su organizador.

                Al guardar primero el organizador, MySQL genera su id, y la carrera ya puede usarlo.
                 */
                tx.commit();
                idOrg = org.getId();
                idCarrera = carrera.getId();
            }

            titulo("2. CREATE: corredores");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Corredor ana = new Corredor("Ana Gil", "600333444");
                Corredor luis = new Corredor("Luis Mora", "600555666");
                s.persist(ana);
                s.persist(luis);

                tx.commit();
                idAna = ana.getId();
                idLuis = luis.getId();
            }

            titulo("3. CREATE: inscripciones (N:M)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Carrera carrera = s.find(Carrera.class, idCarrera);
                Corredor ana = s.find(Corredor.class, idAna);
                Corredor luis = s.find(Corredor.class, idLuis);
                Inscripcion inscripcionAna = new Inscripcion(carrera, ana, 101);
                Inscripcion inscripcionLuis = new Inscripcion(carrera, luis, 102);
                s.persist(inscripcionAna);
                s.persist(inscripcionLuis);

                tx.commit();
                idInscripcionAna = inscripcionAna.getId();
                idInscripcionLuis = inscripcionLuis.getId();
            }

            titulo("4. READ: listados");
            listar(sf);

            titulo("5. UPDATE: entidades normales");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                // Objetos gestionados: basta el setter, el commit guarda los cambios
                Organizador org = s.find(Organizador.class, idOrg);
                org.setTelefono("699000000");

                Carrera carrera = s.find(Carrera.class, idCarrera);
                carrera.setDistanciaKm(23);

                Corredor ana = s.find(Corredor.class, idAna);
                ana.setTelefono("688000000");

                tx.commit();
            }

            titulo("6. UPDATE: atributo de la relación (tiempo)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                // Se busca por su propio id
                Inscripcion inscripcion = s.find(Inscripcion.class, idInscripcionAna);
                inscripcion.setTiempoMinutos(135);

                tx.commit();
            }
            listar(sf);

            titulo("7. DELETE: una inscripción (no borra carrera ni corredor)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Inscripcion inscripcion = s.find(Inscripcion.class, idInscripcionLuis);
                s.remove(inscripcion);

                tx.commit();
            }
            listar(sf);

            titulo("8. DELETE: un corredor (cascade borra sus inscripciones)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Corredor ana = s.find(Corredor.class, idAna);
                s.remove(ana);

                tx.commit();
            }
            listar(sf);

            titulo("9. DELETE: organizador (antes hay que borrar sus carreras)");
            try (Session s = sf.openSession()) {
                Transaction tx = s.beginTransaction();

                Organizador org = s.find(Organizador.class, idOrg);
                for (Carrera carrera : org.getCarreras()) {
                    s.remove(carrera);
                }
                s.flush();            // ejecuta ya el borrado de las carreras
                s.remove(org);

                tx.commit();
            }
            listar(sf);
        }
    }

    // READ: se recorre todo DENTRO de la sesión (si no, LazyInitializationException)
    private static void listar(SessionFactory sf) {
        try (Session s = sf.openSession()) {
            List<Carrera> carreras = s.createSelectionQuery(
                    "from Carrera c join fetch c.organizador", Carrera.class).getResultList();

            if (carreras.isEmpty()) {
                System.out.println("No hay carreras");
            }

            for (Carrera c : carreras) {
                System.out.println("CARRERA " + c.getNombre() + " (" + c.getDistanciaKm()
                        + " km, " + c.getFecha() + ") - Organiza: "
                        + c.getOrganizador().getNombre() + " " + c.getOrganizador().getTelefono());

                for (Inscripcion i : c.getInscripciones()) {
                    String tiempo = "sin tiempo";
                    if (i.getTiempoMinutos() != null) {
                        tiempo = i.getTiempoMinutos() + " min";
                    }
                    System.out.println("   Dorsal " + i.getDorsal() + ": "
                            + i.getCorredor().getNombre() + " - " + tiempo);
                }
            }
        }
    }

    private static void titulo(String texto) {
        System.out.println("\n========== " + texto + " ==========");
    }
}
