package com.horstore.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardStatsDto {

    private Long totalHorses;
    private Double totalRevenue;
    private Long totalBookings;
    private Long totalLeads;
}