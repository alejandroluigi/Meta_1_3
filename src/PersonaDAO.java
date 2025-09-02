import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO implements IPersonaDAO {
    private Connection conn;

    public PersonaDAO() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mariadb://localhost:3307/agenda2",
                    "alejandro",
                    "luigi"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Persona> listarPersonas() throws SQLException {
        List<Persona> lista = new ArrayList<>();
        String sql = "SELECT * FROM personas";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Persona(
                        rs.getInt("id"),
                        rs.getString("nombre")
                ));
            }
        }
        return lista;
    }

    @Override
    public void agregarPersona(String nombre) throws SQLException {
        String sql = "INSERT INTO personas(nombre) VALUES(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarPersona(int id, String nombre) throws SQLException {
        String sql = "UPDATE personas SET nombre=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarPersona(int id) throws SQLException {
        String sql = "DELETE FROM personas WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Telefono> listarTelefonos(int personaId) throws SQLException {
        List<Telefono> lista = new ArrayList<>();
        String sql = "SELECT * FROM telefonos WHERE personaId=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Telefono(
                            rs.getInt("id"),
                            rs.getInt("personaId"),
                            rs.getString("telefono")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public void agregarTelefono(int personaId, String telefono) throws SQLException {
        String sql = "INSERT INTO telefonos(telefono, personaId) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, telefono);
            ps.setInt(2, personaId);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarTelefono(int id) throws SQLException {
        String sql = "DELETE FROM telefonos WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Direccion> listarDirecciones(int personaId) throws SQLException {
        List<Direccion> lista = new ArrayList<>();
        String sql = "SELECT d.id, d.direccion " +
                "FROM direcciones d " +
                "JOIN persona_direccion pd ON d.id = pd.direccionId " +
                "WHERE pd.personaId=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Direccion(
                            rs.getInt("id"),
                            rs.getString("direccion")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public void agregarDireccion(int personaId, String direccion) throws SQLException {
        int direccionId = -1;
        String sqlCheck = "SELECT id FROM direcciones WHERE direccion=?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setString(1, direccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    direccionId = rs.getInt("id");
                }
            }
        }
        if (direccionId == -1) {
            String sqlInsert = "INSERT INTO direcciones(direccion) VALUES(?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, direccion);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) direccionId = rs.getInt(1);
                }
            }
        }

        String sqlRel = "INSERT INTO persona_direccion(personaId, direccionId) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlRel)) {
            ps.setInt(1, personaId);
            ps.setInt(2, direccionId);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarDireccion(int personaId, int direccionId) throws SQLException {
        String sql = "DELETE FROM persona_direccion WHERE personaId=? AND direccionId=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            ps.setInt(2, direccionId);
            ps.executeUpdate();
        }
    }
}
