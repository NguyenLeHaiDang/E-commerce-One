package com.horstore.service;

import com.horstore.dto.DashboardStatsDto;
import com.horstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final HorseRepository horseRepository;
    private final BookingRepository bookingRepository;
    private final OrderRepository orderRepository;
    private final WishlistRepository wishlistRepository;

    @Override
    public DashboardStatsDto getDashboardStats() {

        long totalHorses = horseRepository.count();
        long totalBookings = bookingRepository.count();
        long totalLeads = wishlistRepository.count();
        double revenue = orderRepository.getTotalRevenue();

        return DashboardStatsDto.builder()
                .totalHorses(totalHorses)
                .totalBookings(totalBookings)
                .totalLeads(totalLeads)
                .totalRevenue(revenue)
                .build();
    }
}