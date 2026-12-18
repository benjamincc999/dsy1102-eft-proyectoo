package dao;

import model.Mascota;
import model.Propietario;
import java.sql.SQLException;
import java.util.List;

public interface MascotaDAO {
    List<Mascota> listarTodas() throws SQLException;
    boolean insertar(Mascota mascota) throws SQLException;
    boolean actualizar(Mascota mascota) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    void guardarPropietarioSiNoExiste(Propietario p) throws SQLException;
}
