import java.sql.SQLException;
import java.util.List;

public interface IPersonaDAO {
    List<Persona> listarPersonas() throws SQLException;
    void agregarPersona(String nombre) throws SQLException;
    void actualizarPersona(int id, String nombre) throws SQLException;
    void eliminarPersona(int id) throws SQLException;

    List<Telefono> listarTelefonos(int personaId) throws SQLException;
    void agregarTelefono(int personaId, String telefono) throws SQLException;
    void eliminarTelefono(int id) throws SQLException;

    List<Direccion> listarDirecciones(int personaId) throws SQLException;
    void agregarDireccion(int personaId, String direccion) throws SQLException;
    void eliminarDireccion(int personaId, int direccionId) throws SQLException;
}
