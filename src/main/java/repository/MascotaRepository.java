package repository;

import dao.MascotaDAO;
import model.Mascota;
import java.sql.SQLException;
import java.util.List;

public class MascotaRepository {
    private final MascotaDAO dao;

    public MascotaRepository(MascotaDAO dao) {
        this.dao = dao;
    }

    public List<Mascota> obtenerTodas() throws SQLException {
        return dao.listarTodas();
    }

    public boolean registrar(Mascota mascota) throws SQLException {
        return dao.insertar(mascota);
    }

    public boolean editar(Mascota mascota) throws SQLException {
        return dao.actualizar(mascota);
    }

    public boolean eliminar(String codigo) throws SQLException {
        return dao.eliminar(codigo);
    }
}
