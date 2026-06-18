package com.movieticketbooking.converter;

import com.movieticketbooking.domain.entity.StoredBooking;
import com.movieticketbooking.domain.entity.StoredBookingSeat;
import com.movieticketbooking.domain.entity.StoredCity;
import com.movieticketbooking.domain.entity.StoredDiscountCode;
import com.movieticketbooking.domain.entity.StoredPayment;
import com.movieticketbooking.domain.entity.StoredPricingTier;
import com.movieticketbooking.domain.entity.StoredExpiryByTimeRefundPolicy;
import com.movieticketbooking.domain.entity.StoredRefundPolicy;
import com.movieticketbooking.domain.entity.StoredSeat;
import com.movieticketbooking.domain.entity.StoredSeatLayout;
import com.movieticketbooking.domain.entity.StoredShow;
import com.movieticketbooking.domain.entity.StoredShowSeat;
import com.movieticketbooking.domain.entity.StoredTheater;
import com.movieticketbooking.domain.entity.StoredUser;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.BookingSeat;
import com.movieticketbooking.domain.model.City;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.domain.model.Payment;
import com.movieticketbooking.domain.model.PricingTier;
import com.movieticketbooking.domain.enums.RefundType;
import com.movieticketbooking.domain.model.ExpiryByTimeRefundPolicy;
import com.movieticketbooking.domain.model.RefundPolicy;
import com.movieticketbooking.domain.model.Seat;
import com.movieticketbooking.domain.model.SeatLayout;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.domain.model.ShowSeat;
import com.movieticketbooking.domain.model.Theater;
import com.movieticketbooking.domain.model.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ModelConverter {

    public User toModel(StoredUser stored) {
        if (stored == null) {
            return null;
        }
        return User.builder()
                .userID(stored.getUserID())
                .username(stored.getUsername())
                .password(stored.getPassword())
                .email(stored.getEmail())
                .role(stored.getRole())
                .build();
    }

    public StoredUser toStored(User model) {
        if (model == null) {
            return null;
        }
        return StoredUser.builder()
                .userID(model.getUserID())
                .username(model.getUsername())
                .password(model.getPassword())
                .email(model.getEmail())
                .role(model.getRole())
                .build();
    }

    public City toModel(StoredCity stored) {
        if (stored == null) {
            return null;
        }
        return City.builder()
                .cityID(stored.getCityID())
                .name(stored.getName())
                .build();
    }

    public StoredCity toStored(City model) {
        if (model == null) {
            return null;
        }
        return StoredCity.builder()
                .cityID(model.getCityID())
                .name(model.getName())
                .build();
    }

    public Theater toModel(StoredTheater stored) {
        return toModel(stored, false);
    }

    public Theater toModelWithCity(StoredTheater stored) {
        return toModel(stored, true);
    }

    private Theater toModel(StoredTheater stored, boolean includeCity) {
        if (stored == null) {
            return null;
        }
        return Theater.builder()
                .theaterID(stored.getTheaterID())
                .name(stored.getName())
                .city(includeCity ? toModel(stored.getCity()) : null)
                .build();
    }

    public StoredTheater toStored(Theater model) {
        if (model == null) {
            return null;
        }
        return StoredTheater.builder()
                .theaterID(model.getTheaterID())
                .name(model.getName())
                .city(model.getCity() != null ? cityRef(model.getCity().getCityID()) : null)
                .build();
    }

    public Show toModel(StoredShow stored) {
        return toModel(stored, false);
    }

    public Show toModelWithTheater(StoredShow stored) {
        return toModel(stored, true);
    }

    public Show toModelWithTheaterAndCity(StoredShow stored) {
        if (stored == null) {
            return null;
        }
        Theater theater = stored.getTheater() != null
                ? Theater.builder()
                .theaterID(stored.getTheater().getTheaterID())
                .name(stored.getTheater().getName())
                .city(stored.getTheater().getCity() != null ? toModel(stored.getTheater().getCity()) : null)
                .build()
                : null;
        return Show.builder()
                .showID(stored.getShowID())
                .movieTitle(stored.getMovieTitle())
                .startTime(stored.getStartTime())
                .basePrice(stored.getBasePrice())
                .theater(theater)
                .build();
    }

    private Show toModel(StoredShow stored, boolean includeTheater) {
        if (stored == null) {
            return null;
        }
        return Show.builder()
                .showID(stored.getShowID())
                .movieTitle(stored.getMovieTitle())
                .startTime(stored.getStartTime())
                .basePrice(stored.getBasePrice())
                .theater(includeTheater ? toModelWithCity(stored.getTheater()) : null)
                .build();
    }

    public StoredShow toStored(Show model) {
        if (model == null) {
            return null;
        }
        return StoredShow.builder()
                .showID(model.getShowID())
                .movieTitle(model.getMovieTitle())
                .startTime(model.getStartTime())
                .basePrice(model.getBasePrice())
                .theater(model.getTheater() != null ? theaterRef(model.getTheater().getTheaterID()) : null)
                .build();
    }

    public SeatLayout toModel(StoredSeatLayout stored) {
        if (stored == null) {
            return null;
        }
        return SeatLayout.builder()
                .seatLayoutID(stored.getSeatLayoutID())
                .name(stored.getName())
                .theater(toModel(stored.getTheater()))
                .totalRows(stored.getTotalRows())
                .seatsPerRow(stored.getSeatsPerRow())
                .build();
    }

    public StoredSeatLayout toStored(SeatLayout model) {
        if (model == null) {
            return null;
        }
        return StoredSeatLayout.builder()
                .seatLayoutID(model.getSeatLayoutID())
                .name(model.getName())
                .theater(model.getTheater() != null ? theaterRef(model.getTheater().getTheaterID()) : null)
                .totalRows(model.getTotalRows())
                .seatsPerRow(model.getSeatsPerRow())
                .build();
    }

    public Seat toModel(StoredSeat stored) {
        if (stored == null) {
            return null;
        }
        return Seat.builder()
                .seatID(stored.getSeatID())
                .seatLayout(stored.getSeatLayout() != null
                        ? SeatLayout.builder().seatLayoutID(stored.getSeatLayout().getSeatLayoutID()).build()
                        : null)
                .rowLabel(stored.getRowLabel())
                .seatNumber(stored.getSeatNumber())
                .tier(stored.getTier())
                .build();
    }

    public StoredSeat toStored(Seat model) {
        if (model == null) {
            return null;
        }
        return StoredSeat.builder()
                .seatID(model.getSeatID())
                .seatLayout(model.getSeatLayout() != null ? seatLayoutRef(model.getSeatLayout().getSeatLayoutID()) : null)
                .rowLabel(model.getRowLabel())
                .seatNumber(model.getSeatNumber())
                .tier(model.getTier())
                .build();
    }

    public ShowSeat toModel(StoredShowSeat stored) {
        return toModel(stored, false);
    }

    public ShowSeat toModelWithSeat(StoredShowSeat stored) {
        return toModel(stored, true);
    }

    private ShowSeat toModel(StoredShowSeat stored, boolean includeSeat) {
        if (stored == null) {
            return null;
        }
        return ShowSeat.builder()
                .showSeatID(stored.getShowSeatID())
                .show(stored.getShow() != null ? Show.builder().showID(stored.getShow().getShowID()).build() : null)
                .seat(includeSeat ? toModel(stored.getSeat()) : null)
                .status(stored.getStatus())
                .heldByBookingID(stored.getHeldByBookingID())
                .holdExpiresAt(stored.getHoldExpiresAt())
                .version(stored.getVersion())
                .build();
    }

    public StoredShowSeat toStored(ShowSeat model) {
        if (model == null) {
            return null;
        }
        return StoredShowSeat.builder()
                .showSeatID(model.getShowSeatID())
                .show(model.getShow() != null ? showRef(model.getShow().getShowID()) : null)
                .seat(model.getSeat() != null ? seatRef(model.getSeat().getSeatID()) : null)
                .status(model.getStatus())
                .heldByBookingID(model.getHeldByBookingID())
                .holdExpiresAt(model.getHoldExpiresAt())
                .version(model.getVersion())
                .build();
    }

    public BookingSeat toModel(StoredBookingSeat stored) {
        if (stored == null) {
            return null;
        }
        return BookingSeat.builder()
                .bookingSeatID(stored.getBookingSeatID())
                .showSeat(toModelWithSeat(stored.getShowSeat()))
                .build();
    }

    public StoredBookingSeat toStored(BookingSeat model) {
        if (model == null) {
            return null;
        }
        return StoredBookingSeat.builder()
                .bookingSeatID(model.getBookingSeatID())
                .booking(model.getBooking() != null ? bookingRef(model.getBooking().getBookingID()) : null)
                .showSeat(showSeatRef(model.getShowSeat()))
                .build();
    }

    public Booking toModel(StoredBooking stored) {
        if (stored == null) {
            return null;
        }
        List<BookingSeat> bookingSeats = stored.getBookingSeats() == null
                ? new ArrayList<>()
                : stored.getBookingSeats().stream().map(this::toModel).collect(Collectors.toCollection(ArrayList::new));
        return Booking.builder()
                .bookingID(stored.getBookingID())
                .user(toModel(stored.getUser()))
                .show(toModelWithTheaterAndCity(stored.getShow()))
                .status(stored.getStatus())
                .totalAmount(stored.getTotalAmount())
                .discountCode(toModel(stored.getDiscountCode()))
                .holdExpiresAt(stored.getHoldExpiresAt())
                .createdAt(stored.getCreatedAt())
                .cancelledAt(stored.getCancelledAt())
                .refundAmount(stored.getRefundAmount())
                .bookingSeats(bookingSeats)
                .build();
    }

    public StoredBooking toStored(Booking model) {
        if (model == null) {
            return null;
        }
        return StoredBooking.builder()
                .bookingID(model.getBookingID())
                .user(model.getUser() != null ? userRef(model.getUser().getUserID()) : null)
                .show(model.getShow() != null ? showRef(model.getShow().getShowID()) : null)
                .status(model.getStatus())
                .totalAmount(model.getTotalAmount())
                .discountCode(model.getDiscountCode() != null ? discountCodeRef(model.getDiscountCode().getDiscountCodeID()) : null)
                .holdExpiresAt(model.getHoldExpiresAt())
                .createdAt(model.getCreatedAt())
                .cancelledAt(model.getCancelledAt())
                .refundAmount(model.getRefundAmount())
                .build();
    }

    public Payment toModel(StoredPayment stored) {
        if (stored == null) {
            return null;
        }
        return Payment.builder()
                .paymentID(stored.getPaymentID())
                .booking(toModel(stored.getBooking()))
                .amount(stored.getAmount())
                .status(stored.getStatus())
                .paymentMethod(stored.getPaymentMethod())
                .paidAt(stored.getPaidAt())
                .build();
    }

    public StoredPayment toStored(Payment model) {
        if (model == null) {
            return null;
        }
        return StoredPayment.builder()
                .paymentID(model.getPaymentID())
                .booking(model.getBooking() != null ? bookingRef(model.getBooking().getBookingID()) : null)
                .amount(model.getAmount())
                .status(model.getStatus())
                .paymentMethod(model.getPaymentMethod())
                .paidAt(model.getPaidAt())
                .build();
    }

    public DiscountCode toModel(StoredDiscountCode stored) {
        if (stored == null) {
            return null;
        }
        return DiscountCode.builder()
                .discountCodeID(stored.getDiscountCodeID())
                .code(stored.getCode())
                .discountType(stored.getDiscountType())
                .value(stored.getValue())
                .validFrom(stored.getValidFrom())
                .validTo(stored.getValidTo())
                .maxUses(stored.getMaxUses())
                .currentUses(stored.getCurrentUses())
                .active(stored.isActive())
                .build();
    }

    public StoredDiscountCode toStored(DiscountCode model) {
        if (model == null) {
            return null;
        }
        return StoredDiscountCode.builder()
                .discountCodeID(model.getDiscountCodeID())
                .code(model.getCode())
                .discountType(model.getDiscountType())
                .value(model.getValue())
                .validFrom(model.getValidFrom())
                .validTo(model.getValidTo())
                .maxUses(model.getMaxUses())
                .currentUses(model.getCurrentUses())
                .active(model.isActive())
                .build();
    }

    public RefundPolicy toModel(StoredRefundPolicy stored) {
        if (stored == null) {
            return null;
        }
        if (stored instanceof StoredExpiryByTimeRefundPolicy expiryPolicy) {
            return ExpiryByTimeRefundPolicy.builder()
                    .refundPolicyID(expiryPolicy.getRefundPolicyID())
                    .name(expiryPolicy.getName())
                    .active(expiryPolicy.isActive())
                    .refundType(RefundType.EXPIRY_BY_TIME)
                    .minHoursBeforeShow(expiryPolicy.getMinHoursBeforeShow())
                    .refundPercentage(expiryPolicy.getRefundPercentage())
                    .build();
        }
        throw new IllegalArgumentException("Unsupported refund policy type: " + stored.getClass().getName());
    }

    public StoredRefundPolicy toStored(RefundPolicy model) {
        if (model == null) {
            return null;
        }
        if (model instanceof ExpiryByTimeRefundPolicy expiryPolicy) {
            return StoredExpiryByTimeRefundPolicy.builder()
                    .refundPolicyID(expiryPolicy.getRefundPolicyID())
                    .name(expiryPolicy.getName())
                    .active(expiryPolicy.isActive())
                    .refundType(RefundType.EXPIRY_BY_TIME)
                    .minHoursBeforeShow(expiryPolicy.getMinHoursBeforeShow())
                    .refundPercentage(expiryPolicy.getRefundPercentage())
                    .build();
        }
        throw new IllegalArgumentException("Unsupported refund policy type: " + model.getClass().getName());
    }

    public PricingTier toModel(StoredPricingTier stored) {
        if (stored == null) {
            return null;
        }
        return PricingTier.builder()
                .pricingTierID(stored.getPricingTierID())
                .theater(toModel(stored.getTheater()))
                .tier(stored.getTier())
                .markupPercent(stored.getMarkupPercent())
                .weekendMultiplier(stored.getWeekendMultiplier())
                .build();
    }

    public StoredPricingTier toStored(PricingTier model) {
        if (model == null) {
            return null;
        }
        return StoredPricingTier.builder()
                .pricingTierID(model.getPricingTierID())
                .theater(model.getTheater() != null ? theaterRef(model.getTheater().getTheaterID()) : null)
                .tier(model.getTier())
                .markupPercent(model.getMarkupPercent())
                .weekendMultiplier(model.getWeekendMultiplier())
                .build();
    }

    public List<City> toCityModels(List<StoredCity> storedList) {
        return storedList.stream().map(this::toModel).toList();
    }

    public List<Theater> toTheaterModels(List<StoredTheater> storedList) {
        return storedList.stream().map(this::toModelWithCity).toList();
    }

    public List<Show> toShowModels(List<StoredShow> storedList) {
        return storedList.stream().map(this::toModelWithTheaterAndCity).toList();
    }

    public List<ShowSeat> toShowSeatModels(List<StoredShowSeat> storedList) {
        return storedList.stream().map(this::toModelWithSeat).toList();
    }

    public List<Booking> toBookingModels(List<StoredBooking> storedList) {
        return storedList.stream().map(this::toModel).toList();
    }

    private StoredCity cityRef(String cityID) {
        return cityID == null ? null : StoredCity.builder().cityID(cityID).build();
    }

    private StoredTheater theaterRef(String theaterID) {
        return theaterID == null ? null : StoredTheater.builder().theaterID(theaterID).build();
    }

    private StoredShow showRef(String showID) {
        return showID == null ? null : StoredShow.builder().showID(showID).build();
    }

    private StoredSeat seatRef(String seatID) {
        return seatID == null ? null : StoredSeat.builder().seatID(seatID).build();
    }

    private StoredSeatLayout seatLayoutRef(String seatLayoutID) {
        return seatLayoutID == null ? null : StoredSeatLayout.builder().seatLayoutID(seatLayoutID).build();
    }

    private StoredUser userRef(String userID) {
        return userID == null ? null : StoredUser.builder().userID(userID).build();
    }

    private StoredDiscountCode discountCodeRef(String discountCodeID) {
        return discountCodeID == null ? null : StoredDiscountCode.builder().discountCodeID(discountCodeID).build();
    }

    private StoredBooking bookingRef(String bookingID) {
        return bookingID == null ? null : StoredBooking.builder().bookingID(bookingID).build();
    }

    private StoredShowSeat showSeatRef(String showSeatID) {
        return showSeatID == null ? null : StoredShowSeat.builder().showSeatID(showSeatID).build();
    }

    private StoredShowSeat showSeatRef(ShowSeat model) {
        if (model == null || model.getShowSeatID() == null) {
            return null;
        }
        return StoredShowSeat.builder()
                .showSeatID(model.getShowSeatID())
                .version(model.getVersion())
                .build();
    }
}
