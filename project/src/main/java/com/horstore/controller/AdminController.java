package com.horstore.controller;

import com.horstore.dto.DashboardStatsDto;
import com.horstore.dto.HorseDto;
import com.horstore.entity.Horse;
import com.horstore.repository.*;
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
    private final HorseBreedRepository breedRepository;
    private final HorseGenderRepository genderRepository;
    private final HorseDisciplineRepository disciplineRepository;
    private final HorseTypeRepository typeRepository;
    private final StableRepository stableRepository;
    private final HorseStatusRepository statusRepository;
    private final RoleRepository roleRepository;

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

        // Lấy dữ liệu từ DB và ném sang giao diện Thymeleaf
        model.addAttribute("breeds", breedRepository.findAll());
        model.addAttribute("genders", genderRepository.findAll());
        model.addAttribute("disciplines", disciplineRepository.findAll());
        model.addAttribute("types", typeRepository.findAll());
        model.addAttribute("stables", stableRepository.findAll());
        model.addAttribute("statuses", statusRepository.findAll());
        return "horse-manage";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("roles", roleRepository.findAll());
        return "user-manage";
    }

    @GetMapping("/inquiries")
    public String manageInquiries() {
        return "inquiries";
    }
}