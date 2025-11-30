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

@WebServlet(name = "RegistrarEmpresa", urlPatterns = {"/RegistrarEmpresa"})
public class RegistrarEmpresas extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 📋 Recibir datos del formulario
        String nombre = request.getParameter("nombre");
        String razon = request.getParameter("razon");
        String correo = request.getParameter("correo");
        String ruc = request.getParameter("ruc");
        String rubro = request.getParameter("rubro");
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
            // 1️⃣ INSERTAR EN TABLA: empresas
            // ==========================================
            String sql = "INSERT INTO empresas (nombre, razon, correo, ruc, rubro, clave) VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setString(2, razon);
            ps.setString(3, correo);
            ps.setString(4, ruc);
            ps.setString(5, rubro);
            ps.setString(6, clave); // ⚠️ En producción: hashear con BCrypt
            
            ps.executeUpdate();
            
            // 🔑 Obtener el ID de la empresa recién creada
            int idEmpresa = 0;
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                idEmpresa = rs.getInt(1);
            }
            
            // 💾 Guardar el ID en la sesión para usarlo en el siguiente paso
            HttpSession session = request.getSession();
            session.setAttribute("idEmpresa", idEmpresa);
            session.setAttribute("nombreEmpresa", nombre);
            
            // ✅ Respuesta exitosa - Redirigir a publicar oferta
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Empresa Registrada</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px; max-width:600px; margin:auto;'>");
            out.println("<h2 style='color:#4CAF50;'>✅ Empresa registrada correctamente</h2>");
            out.println("<p>Empresa <strong>" + nombre + "</strong> ha sido registrada.</p>");
            out.println("<p style='color:#666;'>RUC: <strong>" + ruc + "</strong></p>");
            out.println("<p style='color:#666;'>ID asignado: <strong>" + idEmpresa + "</strong></p>");
            out.println("<p style='margin-top:30px; color:#2196F3;'>💼 Ahora puedes publicar tu primera oferta laboral.</p>");
            out.println("<a href='index.html#empresa-publicar' class='btn primary' style='display:inline-block; padding:12px 30px; text-decoration:none; margin-top:20px;'>➡️ Publicar Oferta</a>");
            out.println("</div></body></html>");
            
        } catch (Exception e) {
            e.printStackTrace();
            
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Error</title>");
            out.println("<link rel='stylesheet' href='vista/css/style.css'></head><body>");
            out.println("<div style='text-align:center; padding:50px;'>");
            out.println("<h3 style='color:#f44336;'>❌ Error al registrar empresa</h3>");
            out.println("<p style='color:#666;'>" + e.getMessage() + "</p>");
            
            if (e.getMessage().contains("Duplicate entry")) {
                if (e.getMessage().contains("correo")) {
                    out.println("<p style='color:#ff9800;'>⚠️ El correo ya está registrado.</p>");
                } else if (e.getMessage().contains("ruc")) {
                    out.println("<p style='color:#ff9800;'>⚠️ El RUC ya está registrado.</p>");
                }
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