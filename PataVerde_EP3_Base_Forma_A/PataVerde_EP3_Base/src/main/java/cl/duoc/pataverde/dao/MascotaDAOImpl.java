package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO{
    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT id, id_tipo, nombre, edad, peso, "
                + "raza, vacunado, disponible_adopcion, vive_exterior "
                + "FROM mascota "
                + "ORDER BY id";

        Connection conexion = null;
        PreparedStatement consulta = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);
            resultado = consulta.executeQuery();

            while (resultado.next()) {
                int id = resultado.getInt("id");
                int idTipo = resultado.getInt("id_tipo");
                String nombre = resultado.getString("nombre");
                int edad = resultado.getInt("edad");
                double peso = resultado.getDouble("peso");

                Mascota mascota;
                if (idTipo == 1) {
                    String raza = resultado.getString("raza");
                    boolean vacunado = resultado.getInt("vacunado") == 1;
                    boolean adopcion = resultado.getInt("disponible_adopcion") == 1;
                    Perro perro = new Perro(nombre, edad, peso, raza, vacunado, adopcion);
                    perro.setId(id);
                    mascota = perro;
                } else {
                    boolean exterior = resultado.getInt("vive_exterior") == 1;
                    Gato gato = new Gato(nombre, edad, peso, exterior);
                    gato.setId(id);
                    mascota = gato;
                }

                lista.add(mascota);
            }

            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las mascotas desde la base de datos: " + e.getMessage(), e);
        } finally {
            if (resultado != null) {
                try {
                    resultado.close();
                } catch (SQLException ignored) {
                }
            }
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = "INSERT INTO mascota (id_tipo, nombre, edad, peso, "
                + "raza, vacunado, disponible_adopcion, vive_exterior) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            // Parámetros comunes (índices 2, 3 y 4)
            consulta.setString(2, mascota.getNombre());
            consulta.setInt(3, mascota.getEdad());
            consulta.setDouble(4, mascota.getPeso());

            // Parámetros según el tipo concreto de mascota
            if (mascota instanceof Perro perro) {
                consulta.setInt(1, 1); // 1 = Perro
                consulta.setString(5, perro.getRaza());
                consulta.setInt(6, perro.isVacunado() ? 1 : 0);
                consulta.setInt(7, perro.isDisponibleAdopcion() ? 1 : 0);
                consulta.setNull(8, Types.NUMERIC);
            } else if (mascota instanceof Gato gato) {
                consulta.setInt(1, 2); // 2 = Gato
                consulta.setNull(5, Types.VARCHAR);
                consulta.setNull(6, Types.NUMERIC);
                consulta.setNull(7, Types.NUMERIC);
                consulta.setInt(8, gato.isViveExterior() ? 1 : 0);
            } else {
                throw new PersistenciaException("Error al insertar la mascota: tipo de mascota no válido.");
            }

            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la mascota en la base de datos: " + e.getMessage(), e);
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        String sql = "UPDATE mascota "
                + "SET nombre = ?, edad = ?, peso = ?, "
                + "raza = ?, vacunado = ?, disponible_adopcion = ?, vive_exterior = ? "
                + "WHERE id = ?";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            // Datos comunes (índices 1, 2 y 3)
            consulta.setString(1, mascota.getNombre());
            consulta.setInt(2, mascota.getEdad());
            consulta.setDouble(3, mascota.getPeso());

            // Datos específicos según el tipo (índices 4, 5, 6 y 7)
            if (mascota instanceof Perro perro) {
                consulta.setString(4, perro.getRaza());
                consulta.setInt(5, perro.isVacunado() ? 1 : 0);
                consulta.setInt(6, perro.isDisponibleAdopcion() ? 1 : 0);
                consulta.setNull(7, Types.NUMERIC);
            } else if (mascota instanceof Gato gato) {
                consulta.setNull(4, Types.VARCHAR);
                consulta.setNull(5, Types.NUMERIC);
                consulta.setNull(6, Types.NUMERIC);
                consulta.setInt(7, gato.isViveExterior() ? 1 : 0);
            } else {
                throw new PersistenciaException("Error al actualizar la mascota: tipo de mascota no válido.");
            }

            // Identificador único del registro a modificar (índice 8)
            consulta.setInt(8, mascota.getId());

            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la mascota en la base de datos: " + e.getMessage(), e);
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM mascota WHERE id = ?";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            consulta.setInt(1, id);
            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la mascota de la base de datos: " + e.getMessage(), e);
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
