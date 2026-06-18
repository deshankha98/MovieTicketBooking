package com.movieticketbooking.controller;

import com.movieticketbooking.dto.response.DtoMapper;
import com.movieticketbooking.service.AdminCatalogService;
import com.movieticketbooking.service.BookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@PreAuthorize("hasRole('CUSTOMER')")
public class ShowController {

    private final AdminCatalogService adminCatalogService;
    private final BookingService bookingService;

    public ShowController(AdminCatalogService adminCatalogService, BookingService bookingService) {
        this.adminCatalogService = adminCatalogService;
        this.bookingService = bookingService;
    }

    // In ideal cases we could have had a paginated response but keeping List in this scenario
    @GetMapping
    public List<DtoMapper.ShowResponse> browseShows(
            @RequestParam String cityID,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return adminCatalogService.browseShows(cityID, date).stream()
                .map(DtoMapper::toShowResponse)
                .toList();
    }

    @GetMapping("/{showID}/seats")
    public List<DtoMapper.ShowSeatResponse> getSeatMap(@PathVariable String showID) {
        return bookingService.getShowSeatMap(showID).stream()
                .map(DtoMapper::toShowSeatResponse)
                .toList();
    }
}
