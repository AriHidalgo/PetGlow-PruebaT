package repository;

import dao.MascotaDao;
import dao.OrdenDao;
import dao.TutorDao;
import model.Mascota;
import model.OrdenAtencion;
import model.Tutor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REPOSITORY — Mantiene en memoria todos los tutores, mascotas y órdenes,
 * y le pide a cada DAO que guarde los cambios en MySQL. Sin JavaFX.
 *
 * Regla de oro (igual que en Biblioteca): primero se escribe en la BD y,
 * SOLO si funcionó, se actualiza la lista en memoria.
 */
public class PetGlowRepository {

    private final TutorDao tutorDao = new TutorDao();
    private final MascotaDao mascotaDao = new MascotaDao();
    private final OrdenDao ordenDao = new OrdenDao();

    private final List<Tutor> tutores = new ArrayList<>();
    private final List<Mascota> mascotas = new ArrayList<>();
    private final List<OrdenAtencion> ordenes = new ArrayList<>();

    // ======================= CARGA INICIAL =======================

    /**
     * Lee todo desde MySQL en este orden: tutores -> mascotas -> órdenes.
     * Cada nivel reutiliza los objetos del anterior (mismo Tutor para todas sus mascotas)
     * y al final se cuentan las órdenes de cada tutor para R4.
     */
    public void cargar() throws SQLException {
        tutores.clear();
        mascotas.clear();
        ordenes.clear();

        // 1. Tutores, y un mapa código -> Tutor
        tutores.addAll(tutorDao.listar());
        Map<String, Tutor> mapaTutores = new HashMap<>();
        for (Tutor t : tutores) {
            mapaTutores.put(t.getCodigo(), t);
        }

        // 2. Mascotas unidas a su tutor, y un mapa id -> Mascota
        mascotas.addAll(mascotaDao.listar(mapaTutores));
        Map<Integer, Mascota> mapaMascotas = new HashMap<>();
        for (Mascota m : mascotas) {
            mapaMascotas.put(m.getId(), m);
        }

        // 3. Órdenes unidas a su mascota
        ordenes.addAll(ordenDao.listar(mapaMascotas));

        // 4. R4: cada orden suma 1 al tutor de su mascota (todas sus mascotas cuentan)
        for (OrdenAtencion orden : ordenes) {
            orden.getMascota().getTutor().agregarOrden();
        }
    }

    // ======================= LISTAS =======================

    public List<Tutor> listarTutores() {
        return tutores;
    }

    public List<Mascota> listarMascotas() {
        return mascotas;
    }

    public List<OrdenAtencion> listarOrdenes() {
        return ordenes;
    }

    /** Mascotas de un tutor (para filtrar el ComboBox de mascotas en el formulario). */
    public List<Mascota> mascotasDe(Tutor tutor) {
        List<Mascota> resultado = new ArrayList<>();
        for (Mascota m : mascotas) {
            if (m.getTutor() == tutor) {     // mismo objeto: por eso compartimos los Tutor
                resultado.add(m);
            }
        }
        return resultado;
    }

    // ======================= BÚSQUEDA (RF3) =======================

    /**
     * Devuelve las órdenes cuyo código o datos del tutor/mascota contienen el texto.
     * Sin texto, devuelve todas. No distingue mayúsculas de minúsculas.
     */
    public List<OrdenAtencion> buscar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return new ArrayList<>(ordenes);
        }
        String filtro = texto.trim().toLowerCase();
        List<OrdenAtencion> resultado = new ArrayList<>();
        for (OrdenAtencion orden : ordenes) {
            if (coincide(orden, filtro)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    private boolean coincide(OrdenAtencion orden, String filtro) {
        Mascota mascota = orden.getMascota();
        Tutor tutor = mascota.getTutor();
        return orden.getCodigo().toLowerCase().contains(filtro)      // por identificador
                || tutor.getCodigo().toLowerCase().contains(filtro)  // por datos del tutor
                || tutor.getNombre().toLowerCase().contains(filtro)
                || tutor.getTelefono().contains(filtro)
                || mascota.getNombreMascota().toLowerCase().contains(filtro);
    }

    // ======================= TUTORES Y MASCOTAS =======================

    public void agregarTutor(Tutor tutor) throws SQLException {
        if (buscarTutor(tutor.getCodigo()) != null) {
            throw new IllegalArgumentException("Código de tutor: ya existe un tutor con el código " + tutor.getCodigo() + ".");
        }
        tutorDao.guardar(tutor);
        tutores.add(tutor);
    }

    public void agregarMascota(Mascota mascota) throws SQLException {
        mascotaDao.guardar(mascota);   // aquí MySQL le asigna su id
        mascotas.add(mascota);
    }

    public Tutor buscarTutor(String codigo) {
        for (Tutor t : tutores) {
            if (t.getCodigo().equalsIgnoreCase(codigo)) {
                return t;
            }
        }
        return null;
    }

    public String siguienteCodigoTutor() throws SQLException {
        return tutorDao.siguienteCodigo();
    }

    // ======================= ÓRDENES =======================

    public String siguienteCodigoOrden() throws SQLException {
        return ordenDao.siguienteCodigo();
    }

    /** RF1: guarda una orden nueva y suma 1 al tutor (R4 se recalcula solo). */
    public void agregarOrden(OrdenAtencion orden) throws SQLException {
        for (OrdenAtencion o : ordenes) {
            if (o.getCodigo().equals(orden.getCodigo())) {
                throw new IllegalArgumentException("Código de orden: ya existe una orden con el código " + orden.getCodigo() + ".");
            }
        }
        ordenDao.guardar(orden);
        ordenes.add(orden);
        orden.getMascota().getTutor().agregarOrden();
    }

    /**
     * RF4: reemplaza la orden original por la versión editada.
     * El formulario crea un objeto NUEVO con el mismo código y tipo; así, si una
     * validación falla, la orden original queda intacta.
     * Si la mascota editada es de otro tutor, el conteo de R4 pasa de uno a otro.
     */
    public void editarOrden(OrdenAtencion original, OrdenAtencion editada) throws SQLException {
        if (!original.getCodigo().equals(editada.getCodigo())) {
            throw new IllegalArgumentException("Código de orden: no se puede modificar.");
        }
        if (original.getClass() != editada.getClass()) {
            throw new IllegalArgumentException("Tipo de servicio: no se puede modificar al editar.");
        }
        editada.setEstado(original.getEstado());   // editar no cambia el estado

        ordenDao.actualizar(editada);

        int posicion = ordenes.indexOf(original);
        ordenes.set(posicion, editada);

        Tutor tutorAnterior = original.getMascota().getTutor();
        Tutor tutorNuevo = editada.getMascota().getTutor();
        if (tutorAnterior != tutorNuevo) {
            tutorAnterior.quitarOrden();
            tutorNuevo.agregarOrden();
        }
    }

    /** RF5: elimina la orden y resta 1 al tutor (R4 se recalcula solo). */
    public void eliminarOrden(OrdenAtencion orden) throws SQLException {
        ordenDao.eliminar(orden);
        ordenes.remove(orden);
        orden.getMascota().getTutor().quitarOrden();
    }

    /**
     * C3/C6: avanza el estado (Registrada -> En atención -> Finalizada) y lo guarda.
     * Si la BD falla, se devuelve el estado anterior para que memoria y BD no difieran.
     */
    public void avanzarEstado(OrdenAtencion orden) throws SQLException {
        var estadoAnterior = orden.getEstado();
        orden.avanzarEstado();          // lanza IllegalStateException si ya está finalizada
        try {
            ordenDao.actualizar(orden);
        } catch (SQLException e) {
            orden.setEstado(estadoAnterior);
            throw e;
        }
    }
}