package dao;

import db.ConexionDB;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO {

    @Override
    public List<Mascota> listarTodas() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = """
            SELECT m.codigo, m.tipo, m.nombre, m.edad, m.estado,
                   m.raza_o_pelo, m.es_grande_o_indoor,
                   p.rut, p.nombre AS prop_nombre, p.telefono
            FROM mascotas m
            JOIN propietarios p ON m.rut_propietario = p.rut
            ORDER BY m.codigo
            """;
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Propietario prop = new Propietario(
                    rs.getString("rut"),
                    rs.getString("prop_nombre"),
                    rs.getString("telefono")
                );
                String tipo = rs.getString("tipo");
                EstadoMascota estado = EstadoMascota.valueOf(rs.getString("estado"));
                if ("PERRO".equalsIgnoreCase(tipo)) {
                    lista.add(new Perro(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        estado,
                        prop,
                        rs.getString("raza_o_pelo"),
                        rs.getBoolean("es_grande_o_indoor")
                    ));
                } else {
                    lista.add(new Gato(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        estado,
                        prop,
                        rs.getString("raza_o_pelo"),
                        rs.getBoolean("es_grande_o_indoor")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public void guardarPropietarioSiNoExiste(Propietario p) throws SQLException {
        String sql = """
            INSERT INTO propietarios (rut, nombre, telefono)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)
            """;
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean insertar(Mascota m) throws SQLException {
        guardarPropietarioSiNoExiste(m.getPropietario());
        String sql = """
            INSERT INTO mascotas (codigo, tipo, nombre, edad, estado, rut_propietario, raza_o_pelo, es_grande_o_indoor)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getTipo());
            ps.setString(3, m.getNombre());
            ps.setInt(4, m.getEdad());
            ps.setString(5, m.getEstado().name());
            ps.setString(6, m.getPropietario().getRut());
            ps.setString(7, m.getDetallePrincipal());
            ps.setBoolean(8, m.getFlagEspecifico());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Mascota m) throws SQLException {
        guardarPropietarioSiNoExiste(m.getPropietario());
        String sql = """
            UPDATE mascotas
            SET tipo = ?, nombre = ?, edad = ?, estado = ?, rut_propietario = ?, raza_o_pelo = ?, es_grande_o_indoor = ?
            WHERE codigo = ?
            """;
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getTipo());
            ps.setString(2, m.getNombre());
            ps.setInt(3, m.getEdad());
            ps.setString(4, m.getEstado().name());
            ps.setString(5, m.getPropietario().getRut());
            ps.setString(6, m.getDetallePrincipal());
            ps.setBoolean(7, m.getFlagEspecifico());
            ps.setString(8, m.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE codigo = ?";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }
}
