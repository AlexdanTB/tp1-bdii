package com.mycompany.citasv2;

import java.sql.*;

/**
 *
 * @author alexd
 */
public class Citasv2 {
    
    private static final String URL = "jdbc:mysql://localhost:3306/citasv2?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "gestor1";
    private static final String PASSWORD = "Gestor123!";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            
            System.out.println("=== DEMOSTRACIÓN DE TRIGGERS ===\n");
            
            // 1. Mostrar citas pendientes
            System.out.println("--- CITAS PENDIENTES ---");
            mostrarCitasPendientes(conn);
            
            // 2. Intentar agendar cita duplicada (dispara trigger)
            System.out.println("\n--- PRUEBA: CITA DUPLICADA ---");
            agendarCita(conn, "2025-06-15", "10:00:00", "ABC1234", "1712374477", 1, 1);
            
            // 3. Mostrar log de cambios (generado por triggers)
            System.out.println("\n--- LOG DE CAMBIOS (TRIGGERS) ---");
            mostrarLogCambios(conn);
            
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private static void mostrarCitasPendientes(Connection conn) throws SQLException {
        String sql = "SELECT id, placa, fecha, hora FROM v_citas_detalle WHERE estado = 'Pendiente' LIMIT 5";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d | Placa: %s | Fecha: %s | Hora: %s%n",
                    rs.getInt("id"), rs.getString("placa"), rs.getDate("fecha"), rs.getTime("hora"));
            }
        }
    }
    
    private static void agendarCita(Connection conn, String fecha, String hora, 
                                     String placa, String ci, int tramite, int centro) {
        String sql = "{call sp_agendar_cita(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, fecha);
            cs.setString(2, hora);
            cs.setString(3, placa);
            cs.setString(4, ci);
            cs.setInt(5, tramite);
            cs.setInt(6, centro);
            cs.execute();
            System.out.println("✓ Cita agendada exitosamente");
        } catch (SQLException e) {
            System.out.println("✗ TRIGGER ACTIVADO: " + e.getMessage());
        }
    }
    
    private static void mostrarLogCambios(Connection conn) throws SQLException {
        String sql = "SELECT * FROM log_cambios_citas ORDER BY fecha_cambio DESC LIMIT 5";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("[%s] Cita %d: %s - %s%n",
                    rs.getTimestamp("fecha_cambio"), rs.getInt("id_cita"),
                    rs.getString("accion"), rs.getString("detalle_nuevo"));
            }
        }
    }
}
