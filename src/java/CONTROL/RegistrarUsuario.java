package CONTROL;

import MODELO.dbConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet(name = "RegistrarUsuario", urlPatterns = {"/RegistrarUsuario"})
public class RegistrarUsuario extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 📋 Recibir datos del Paso 1
        String nombre = request.getParameter("nombre");
        String apellidos = request.getParameter("apellidos");
        String correo = request.getParameter("correo");
        String clave = request.getParameter("clave");
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        Connection con = null;
        
        try {
            con = dbConnection.conectar();
            
            if (con == null) {
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Error</title>");
                out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
                out.println("<div style='text-align:center; padding:50px;'>");
                out.println("<h3>❌ No se pudo conectar con la base de datos.</h3>");
                out.println("<a href='index.html' class='btn ghost'>Volver</a>");
                out.println("</div></body></html>");
                return;
            }
            
            // ==========================================
            // 1️⃣ INSERTAR EN TABLA: usuarios
            // ==========================================
            String sql = "INSERT INTO usuarios (nombre, apellidos, correo, clave) VALUES (?, ?, ?, ?)";
            
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setString(2, apellidos);
            ps.setString(3, correo);
            ps.setString(4, clave); // ⚠️ En producción: hashear con BCrypt
            
            ps.executeUpdate();
            
            // 🔑 Obtener el ID del usuario recién creado
            int idUsuario = 0;
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                idUsuario = rs.getInt(1);
            }
            
            // 💾 Guardar el ID en la sesión para usarlo en el siguiente paso
            HttpSession session = request.getSession();
            session.setAttribute("idUsuario", idUsuario);
            session.setAttribute("nombreUsuario", nombre);
            
            // ✅ Respuesta exitosa - Indicar que debe continuar
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Usuario Registrado</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px; max-width:600px; margin:auto;'>");
            out.println("<h2 style='color:#4CAF50;'>✅ Paso 1 completado</h2>");
            out.println("<p>Usuario <strong>" + nombre + "</strong> registrado correctamente.</p>");
            out.println("<p style='color:#666;'>ID asignado: <strong>" + idUsuario + "</strong></p>");
            out.println("<p style='margin-top:30px; color:#ff9800;'>⚠️ Ahora completa tus habilidades para finalizar el registro.</p>");
            out.println("<a href='index.html#usuario-habilidades' class='btn primary' style='display:inline-block; padding:12px 30px; text-decoration:none; margin-top:20px;'>➡️ Continuar al Paso 2</a>");
            out.println("</div></body></html>");
            
        } catch (Exception e) {
            e.printStackTrace();
            
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error al registrar usuario</h3>");
            out.println("<p style='color:#666;'>" + e.getMessage() + "</p>");
            
            if (e.getMessage().contains("Duplicate entry")) {
                out.println("<p style='color:#ff9800;'>⚠️ El correo ya está registrado. Intenta con otro.</p>");
            }
            
            out.println("<a href='index.html' class='btn ghost' style='display:inline-block; padding:12px 30px; text-decoration:none; margin-top:20px;'>🔙 Volver</a>");
            out.println("</div></body></html>");
            
        } finally {
            if (con != null) {
                try { con.close(); } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }
}