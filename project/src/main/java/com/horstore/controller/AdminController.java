package com.horstore.controller;

import com.horstore.dto.DashboardStatsDto;
import com.horstore.entity.Horse;
import com.horstore.service.DashboardService;
import com.horstore.service.HorseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final HorseService horseService;
    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        // We don't need to manually check isAdmin here because
        // SecurityConfig .requestMatchers("/admin/**").hasRole("ADMIN") handles it!

        String username = authentication.getName();
        model.addAttribute("adminEmail", username);

        String initials = (username != null && username.length() >= 2)
                ? username.substring(0, 2).toUpperCase()
                : "AD";
        model.addAttribute("initials", initials);
        // Lấy dữ liệu thống kê dashboard
        DashboardStatsDto stats = dashboardService.getDashboardStats();

        model.addAttribute("totalHorses", stats.getTotalHorses());
        model.addAttribute("revenue", stats.getTotalRevenue());
        model.addAttribute("totalBookings", stats.getTotalBookings());
        model.addAttribute("totalLeads", stats.getTotalLeads());

        // Ensure this file exists at: src/main/resources/templates/admin-dashboard.html
        return "admin-dashboard";
    }

    @GetMapping("/horses")
    public String manageHorses(Model model) {
        // Fetch from horseService.getAllHorses()
        List<Horse> horses = horseService.getAllHorses();

        model.addAttribute("horses", horses);
        return "horse-manage";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        // In the future, fetch from userService.findAll()
        return "user-manage";
    }

    @PostMapping("/horses/create")
    public String createHorse(@ModelAttribute Horse horse) {

        horseService.saveHorse(horse);

        return "redirect:/admin/horses";
    }

    @PostMapping("/horses/update")
    public String updateHorse(@ModelAttribute Horse horse) {

        horseService.saveHorse(horse);

        return "redirect:/admin/horses";
    }

    @PostMapping("/horses/delete/{id}")
    public String deleteHorse(@PathVariable Long id) {

        horseService.deleteHorse(id);

        return "redirect:/admin/horses";
    }
}