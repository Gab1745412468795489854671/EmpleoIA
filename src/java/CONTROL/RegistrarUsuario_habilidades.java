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

@WebServlet(name = "RegistrarUsuario_habilidades", urlPatterns = {"/RegistrarUsuario_habilidades"})
public class RegistrarUsuario_habilidades extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 🎓 Recibir datos del Paso 2
        String profesion = request.getParameter("profesion");
        String habilidades = request.getParameter("habilidades");
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        // 🔑 Recuperar el ID del usuario desde la sesión
        HttpSession session = request.getSession();
        Integer idUsuario = (Integer) session.getAttribute("idUsuario");
        String nombreUsuario = (String) session.getAttribute("nombreUsuario");
        
        // ⚠️ Verificar que existe un usuario en sesión
        if (idUsuario == null) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error: No hay usuario registrado</h3>");
            out.println("<p>Debes completar primero el <strong>Paso 1</strong> (Detalles Usuario).</p>");
            out.println("<a href='index.html' class='btn primary'>Ir al Paso 1</a>");
            out.println("</div></body></html>");
            return;
        }
        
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
            // 2️⃣ INSERTAR EN TABLA: usuario_habilidades
            // ==========================================
            String sql = "INSERT INTO usuario_habilidades (id_usuario, profesion, habilidades) VALUES (?, ?, ?)";
            
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ps.setString(2, profesion);
            ps.setString(3, habilidades);
            
            int filas = ps.executeUpdate();
            
            // 🧹 Limpiar la sesión
            session.removeAttribute("idUsuario");
            session.removeAttribute("nombreUsuario");
            
            // 🎉 Respuesta exitosa
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Registro Completo</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px; max-width:600px; margin:auto;'>");
            out.println("<h2 style='color:#4CAF50;'>🎉 ¡Registro completado con éxito!</h2>");
            out.println("<div style='background:#f5f5f5; padding:20px; border-radius:8px; margin:20px 0; text-align:left;'>");
            out.println("<p><strong>📋 Resumen de tu perfil:</strong></p>");
            out.println("<p><strong>👤 Nombre:</strong> " + nombreUsuario + "</p>");
            out.println("<p><strong>💼 Profesión:</strong> " + profesion + "</p>");
            out.println("<p><strong>🎯 Habilidades:</strong> " + habilidades + "</p>");
            out.println("<p><strong>🆔 ID Usuario:</strong> " + idUsuario + "</p>");
            out.println("</div>");
            out.println("<a href='index.html' class='btn primary' style='display:inline-block; padding:12px 30px; text-decoration:none; margin:10px;'>🏠 Ir al inicio</a>");
            out.println("<a href='perfil.jsp?id=" + idUsuario + "' class='btn ghost' style='display:inline-block; padding:12px 30px; text-decoration:none; margin:10px;'>👤 Ver mi perfil</a>");
            out.println("</div></body></html>");
            
        } catch (Exception e) {
            e.printStackTrace();
            
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error al registrar habilidades</h3>");
            out.println("<p style='color:#666;'>" + e.getMessage() + "</p>");
            out.println("<a href='index.html' class='btn ghost' style='display:inline-block; padding:12px 30px; text-decoration:none; margin-top:20px;'>🔙 Volver</a>");
            out.println("</div></body></html>");
            
        } finally {
            if (con != null) {
                try { con.close(); } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }
}