package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.DashboardService;
import com.example.expedientes_juridicos.Service.DashboardService.DashboardData;
import com.example.expedientes_juridicos.Service.ActivityItem;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String role = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .filter(authority ->
                        authority.equals("ROLE_ADMIN")
                                || authority.equals("ROLE_ABOGADO"))
                .findFirst()
                .orElse(null);

        if (role == null) {
            return "redirect:/login?error=true";
        }

        // Obtener estadísticas
        DashboardData statistics =
                dashboardService.getStatistics(
                        authentication.getName(),
                        role
                );

        // Obtener actividades recientes
        List<ActivityItem> activities;

        if ("ROLE_ADMIN".equals(role)) {

            activities = dashboardService.getRecentActivitiesAdmin();

        } else {

            String email = dashboardService.getUserEmail(
                    authentication.getName()
            );

            Long lawyerId = email == null
                    ? null
                    : dashboardService.getLawyerIdByEmail(email);

            activities = lawyerId == null
                    ? List.of()
                    : dashboardService.getRecentActivitiesLawyer(lawyerId);
        }

        // Enviar información a dashboard.html
        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);

        model.addAttribute("totalFiles", statistics.getTotalFiles());
        model.addAttribute("totalClients", statistics.getTotalClients());
        model.addAttribute("totalAppointments", statistics.getTotalAppointments());
        model.addAttribute("totalTasks", statistics.getTotalTasks());

        model.addAttribute("recentActivities", activities);

        return "dashboard";
    }

    // Abrir vista de gestión de usuarios
    @GetMapping("/users")
    public String users(Authentication authentication) {

        if (authentication == null) {
            return "redirect:/login";
        }

        return "users";
    }
}
