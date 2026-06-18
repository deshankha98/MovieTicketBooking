package com.movieticketbooking.controller;

import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.dto.request.*;
import com.movieticketbooking.dto.response.DtoMapper;
import com.movieticketbooking.exception.ErrorCode;
import com.movieticketbooking.exception.MovieTicketManagementException;
import com.movieticketbooking.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminCatalogService adminCatalogService;

    public AdminController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @PostMapping("/cities")
    @ResponseStatus(HttpStatus.CREATED)
    public DtoMapper.CityResponse createCity(@Valid @RequestBody CreateCityRequest request) {
        return DtoMapper.toCityResponse(adminCatalogService.createCity(request.getName()));
    }

    @GetMapping("/cities")
    public List<DtoMapper.CityResponse> getCities() {
        return adminCatalogService.getAllCities().stream()
                .map(DtoMapper::toCityResponse)
                .toList();
    }

    @PostMapping("/theaters")
    @ResponseStatus(HttpStatus.CREATED)
    public DtoMapper.TheaterResponse createTheater(@Valid @RequestBody CreateTheaterRequest request) {
        return DtoMapper.toTheaterResponse(adminCatalogService.createTheater(request.getCityID(), request.getName()));
    }

    @GetMapping("/cities/{cityID}/theaters")
    public List<DtoMapper.TheaterResponse> getTheaters(@PathVariable String cityID) {
        return adminCatalogService.getTheatersByCity(cityID).stream()
                .map(DtoMapper::toTheaterResponse)
                .toList();
    }

    @PostMapping("/shows")
    @ResponseStatus(HttpStatus.CREATED)
    public DtoMapper.ShowResponse createShow(@Valid @RequestBody CreateShowRequest request) {
        return DtoMapper.toShowResponse(adminCatalogService.createShow(
                request.getTheaterID(),
                request.getMovieTitle(),
                request.getStartTime(),
                request.getBasePrice()
        ));
    }

    @PostMapping("/theaters/{theaterID}/seat-layouts")
    @ResponseStatus(HttpStatus.CREATED)
    public void createSeatLayout(@PathVariable String theaterID,
                                 @Valid @RequestBody CreateSeatLayoutRequest request) {
        adminCatalogService.createSeatLayout(
                theaterID,
                request.getName(),
                request.getTotalRows(),
                request.getSeatsPerRow()
        );
    }

    @GetMapping("/theaters/{theaterID}/seats")
    public List<DtoMapper.SeatResponse> showSeats(@PathVariable String theaterID) {
        return adminCatalogService.showSeats(theaterID).stream()
                .map(DtoMapper::toSeatResponse)
                .toList();
    }

    @PutMapping("/theaters/{theaterID}/seats/{seatID}")
    public DtoMapper.SeatResponse updateSeat(@PathVariable String theaterID,
                                             @PathVariable String seatID,
                                             @Valid @RequestBody UpdateSeatRequest request) {
        if (!seatID.equals(request.getSeatID())) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Path seatID must match request seatID");
        }
        return DtoMapper.toSeatResponse(adminCatalogService.updateSeat(
                theaterID,
                request.getSeatID(),
                request.getSeatLayoutID(),
                request.getRowLabel(),
                request.getSeatNumber(),
                request.getSeatTier()
        ));
    }

    @PostMapping("/theaters/{theaterID}/pricing-tiers")
    @ResponseStatus(HttpStatus.CREATED)
    public void createPricingTier(@PathVariable String theaterID,
                                  @Valid @RequestBody CreatePricingTierRequest request) {
        adminCatalogService.createPricingTier(
                theaterID,
                request.getTier(),
                request.getMarkupPercent(),
                request.getWeekendMultiplier()
        );
    }

    @PostMapping("/refund-policies")
    @ResponseStatus(HttpStatus.CREATED)
    public void createRefundPolicy(@Valid @RequestBody CreateRefundPolicyRequest request) {
        adminCatalogService.createRefundPolicy(
                request.getName(),
                request.getMinHoursBeforeShow(),
                request.getRefundPercent()
        );
    }

    @PostMapping("/discount-codes")
    @ResponseStatus(HttpStatus.CREATED)
    public void createDiscountCode(@Valid @RequestBody CreateDiscountCodeRequest request) {
        DiscountCode discountCode = DiscountCode.builder()
                .code(request.getCode())
                .discountType(request.getDiscountType())
                .value(request.getValue())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .maxUses(request.getMaxUses())
                .active(true)
                .build();
        adminCatalogService.createDiscountCode(discountCode);
    }
}
