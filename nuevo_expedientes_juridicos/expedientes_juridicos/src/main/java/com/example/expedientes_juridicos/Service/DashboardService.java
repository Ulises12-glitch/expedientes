package com.example.expedientes_juridicos.Service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardData getStatistics(String username, String role) {

        DashboardData data = new DashboardData();

        // ADMINISTRADOR: estadísticas generales
        if ("ROLE_ADMIN".equals(role)) {

            data.setTotalFiles(count(
                    "SELECT COUNT(*) FROM files"
            ));

            data.setTotalClients(count(
                    "SELECT COUNT(*) FROM client"
            ));

            data.setTotalAppointments(count(
                    "SELECT COUNT(*) FROM appointments " +
                            "WHERE start_date >= CURRENT_TIMESTAMP"
            ));

            data.setTotalTasks(count(
                    "SELECT COUNT(*) FROM tasks t " +
                            "JOIN status s ON t.id_status = s.id_status " +
                            "WHERE LOWER(s.status) IN " +
                            "('tarea pendiente', 'tarea en proceso')"
            ));

            return data;
        }

        // ABOGADO: identificar su cuenta
        if ("ROLE_ABOGADO".equals(role)) {

            List<Long> userIds = jdbcTemplate.query(
                    "SELECT id_user FROM users " +
                            "WHERE LOWER(username) = LOWER(?)",
                    (rs, rowNum) -> rs.getLong("id_user"),
                    username
            );

            if (userIds.isEmpty()) {
                throw new IllegalStateException(
                        "No se encontró la cuenta del abogado."
                );
            }

            Long userId = userIds.get(0);

            List<String> emails = jdbcTemplate.query(
                    "SELECT email FROM users WHERE id_user = ?",
                    (rs, rowNum) -> rs.getString("email"),
                    userId
            );

            String email = emails.get(0);

            // Relacionar usuario con abogado mediante correo
            List<Long> lawyerIds = jdbcTemplate.query(
                    "SELECT id_lawyer FROM lawyer " +
                            "WHERE LOWER(email) = LOWER(?)",
                    (rs, rowNum) -> rs.getLong("id_lawyer"),
                    email
            );

            if (lawyerIds.isEmpty()) {
                return data;
            }

            Long lawyerId = lawyerIds.get(0);

            // Expedientes del abogado
            data.setTotalFiles(count(
                    "SELECT COUNT(*) FROM files WHERE id_lawyer = ?",
                    lawyerId
            ));

            // Clientes relacionados con sus expedientes
            data.setTotalClients(count(
                    "SELECT COUNT(DISTINCT id_client) FROM files " +
                            "WHERE id_lawyer = ?",
                    lawyerId
            ));

            // Citas del abogado
            data.setTotalAppointments(count(
                    "SELECT COUNT(*) FROM appointments " +
                            "WHERE id_lawyer = ? " +
                            "AND start_date >= CURRENT_TIMESTAMP",
                    lawyerId
            ));

            // Tareas asignadas al usuario abogado
            data.setTotalTasks(count(
                    "SELECT COUNT(*) FROM tasks t " +
                            "JOIN status s ON t.id_status = s.id_status " +
                            "WHERE t.id_user = ? " +
                            "AND LOWER(s.status) IN " +
                            "('tarea pendiente', 'tarea en proceso')",
                    userId
            ));
        }

        return data;
    }

    private Long count(String sql, Object... parameters) {
        Long result = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                parameters
        );

        return result != null ? result : 0L;
    }

    public static class DashboardData {

        private Long totalFiles = 0L;
        private Long totalClients = 0L;
        private Long totalAppointments = 0L;
        private Long totalTasks = 0L;

        public Long getTotalFiles() {
            return totalFiles;
        }

        public void setTotalFiles(Long totalFiles) {
            this.totalFiles = totalFiles;
        }

        public Long getTotalClients() {
            return totalClients;
        }

        public void setTotalClients(Long totalClients) {
            this.totalClients = totalClients;
        }

        public Long getTotalAppointments() {
            return totalAppointments;
        }

        public void setTotalAppointments(Long totalAppointments) {
            this.totalAppointments = totalAppointments;
        }

        public Long getTotalTasks() {
            return totalTasks;
        }

        public void setTotalTasks(Long totalTasks) {
            this.totalTasks = totalTasks;
        }
    }

    // Actividades recientes para el administrador
    public List<ActivityItem> getRecentActivitiesAdmin() {

        String sql = """
                SELECT
                    h.action,
                    h.descripcion,
                    f.num_file,
                    h.date_time
                FROM cases_history h
                INNER JOIN files f ON h.id_file = f.id_file
                ORDER BY h.date_time DESC
                LIMIT 5
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ActivityItem(
                        rs.getString("action"),
                        rs.getString("descripcion"),
                        rs.getString("num_file"),
                        rs.getTimestamp("date_time").toLocalDateTime()
                )
        );
    }

    // Actividades recientes del abogado
    public List<ActivityItem> getRecentActivitiesLawyer(Long lawyerId) {

        String sql = """
                SELECT
                    h.action,
                    h.descripcion,
                    f.num_file,
                    h.date_time
                FROM cases_history h
                INNER JOIN files f ON h.id_file = f.id_file
                WHERE f.id_lawyer = ?
                ORDER BY h.date_time DESC
                LIMIT 5
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                        new ActivityItem(
                                rs.getString("action"),
                                rs.getString("descripcion"),
                                rs.getString("num_file"),
                                rs.getTimestamp("date_time").toLocalDateTime()
                        ),
                lawyerId
        );
    }

    // Obtener el identificador del abogado por correo
    public Long getLawyerIdByEmail(String email) {

        List<Long> lawyerIds = jdbcTemplate.query(
                "SELECT id_lawyer FROM lawyer WHERE LOWER(email) = LOWER(?)",
                (rs, rowNum) -> rs.getLong("id_lawyer"),
                email
        );

        return lawyerIds.isEmpty() ? null : lawyerIds.get(0);
    }


    // Obtener correo electrónico del usuario conectado
    public String getUserEmail(String username) {

        List<String> emails = jdbcTemplate.query(
                "SELECT email FROM users WHERE LOWER(username) = LOWER(?)",
                (rs, rowNum) -> rs.getString("email"),
                username
        );

        return emails.isEmpty() ? null : emails.get(0);
    }


}
