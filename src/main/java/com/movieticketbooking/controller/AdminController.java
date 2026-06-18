package com.movieticketbooking.controller;

import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.dto.request.CreateCityRequest;
import com.movieticketbooking.dto.request.CreateDiscountCodeRequest;
import com.movieticketbooking.dto.request.CreatePricingTierRequest;
import com.movieticketbooking.dto.request.CreateRefundPolicyRequest;
import com.movieticketbooking.dto.request.CreateSeatLayoutRequest;
import com.movieticketbooking.dto.request.CreateShowRequest;
import com.movieticketbooking.dto.request.CreateTheaterRequest;
import com.movieticketbooking.dto.response.DtoMapper;
import com.movieticketbooking.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
        return DtoMapper.toTheaterResponse(adminCatalogService.createTheater(request.getCityId(), request.getName()));
    }

    @GetMapping("/cities/{cityId}/theaters")
    public List<DtoMapper.TheaterResponse> getTheaters(@PathVariable Long cityId) {
        return adminCatalogService.getTheatersByCity(cityId).stream()
                .map(DtoMapper::toTheaterResponse)
                .toList();
    }

    @PostMapping("/shows")
    @ResponseStatus(HttpStatus.CREATED)
    public DtoMapper.ShowResponse createShow(@Valid @RequestBody CreateShowRequest request) {
        return DtoMapper.toShowResponse(adminCatalogService.createShow(
                request.getTheaterId(),
                request.getMovieTitle(),
                request.getStartTime(),
                request.getBasePrice()
        ));
    }

    @PostMapping("/theaters/{theaterId}/seat-layouts")
    @ResponseStatus(HttpStatus.CREATED)
    public void createSeatLayout(@PathVariable Long theaterId,
                                 @Valid @RequestBody CreateSeatLayoutRequest request) {
        adminCatalogService.createSeatLayout(
                theaterId,
                request.getName(),
                request.getTotalRows(),
                request.getSeatsPerRow()
        );
    }

    @PostMapping("/theaters/{theaterId}/pricing-tiers")
    @ResponseStatus(HttpStatus.CREATED)
    public void createPricingTier(@PathVariable Long theaterId,
                                  @Valid @RequestBody CreatePricingTierRequest request) {
        adminCatalogService.createPricingTier(
                theaterId,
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
        DiscountCode discountCode = new DiscountCode();
        discountCode.setCode(request.getCode());
        discountCode.setDiscountType(request.getDiscountType());
        discountCode.setValue(request.getValue());
        discountCode.setValidFrom(request.getValidFrom());
        discountCode.setValidTo(request.getValidTo());
        discountCode.setMaxUses(request.getMaxUses());
        discountCode.setActive(true);
        adminCatalogService.createDiscountCode(discountCode);
    }
}
