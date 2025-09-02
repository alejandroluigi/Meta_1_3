import java.sql.SQLException;
import java.util.List;

public class PersonaService {
    private IPersonaDAO dao;

    public PersonaService(IPersonaDAO dao) {
        this.dao = dao;
    }

    public List<Persona> obtenerPersonas() throws SQLException {
        return dao.listarPersonas();
    }

    public void registrarPersona(String nombre) throws SQLException {
        dao.agregarPersona(nombre);
    }

    public void modificarPersona(int id, String nombre) throws SQLException {
        dao.actualizarPersona(id, nombre);
    }

    public void borrarPersona(int id) throws SQLException {
        dao.eliminarPersona(id);
    }

    public List<Telefono> obtenerTelefonos(int personaId) throws SQLException {
        return dao.listarTelefonos(personaId);
    }

    public void registrarTelefono(int personaId, String numero) throws SQLException {
        dao.agregarTelefono(personaId, numero);
    }

    public void borrarTelefono(int id) throws SQLException {
        dao.eliminarTelefono(id);
    }

    public List<Direccion> obtenerDirecciones(int personaId) throws SQLException {
        return dao.listarDirecciones(personaId);
    }

    public void registrarDireccion(int personaId, String direccion) throws SQLException {
        dao.agregarDireccion(personaId, direccion);
    }

    public void borrarDireccion(int personaId, int direccionId) throws SQLException {
        dao.eliminarDireccion(personaId, direccionId);
    }
}
