package com.CarRentalII.service;

import com.CarRentalII.model.Booking;
import com.CarRentalII.model.PriceBreakdown;
import com.CarRentalII.model.Vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Centralizes all pricing rules: discounts, GST, late fees, and cancellation fees.
 */
public final class PricingPolicy {
    public static final BigDecimal GST_RATE = new BigDecimal("0.18");
    public static final int WEEKLY_DISCOUNT_MIN_DAYS = 7;
    public static final BigDecimal WEEKLY_DISCOUNT_RATE = new BigDecimal("0.10");
    public static final int MONTHLY_DISCOUNT_MIN_DAYS = 30;
    public static final BigDecimal MONTHLY_DISCOUNT_RATE = new BigDecimal("0.15");
    public static final BigDecimal LATE_FEE_MULTIPLIER = new BigDecimal("1.50");
    public static final BigDecimal SAME_DAY_OR_LATE_CANCELLATION_RATE = new BigDecimal("0.10");

    private PricingPolicy() {
    }

    public static PriceBreakdown calculateInitialPrice(Vehicle vehicle, int rentalDays) {
        BigDecimal baseAmount = vehicle.calculateBaseRent(rentalDays);
        BigDecimal extraCharges = vehicle.calculateExtraCharges(rentalDays);
        BigDecimal subtotal = baseAmount.add(extraCharges);

        BigDecimal discountRate = getDiscountRate(rentalDays);
        BigDecimal discount = scale(subtotal.multiply(discountRate));
        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal tax = scale(taxableAmount.multiply(GST_RATE));
        BigDecimal total = scale(taxableAmount.add(tax));

        return new PriceBreakdown(
                baseAmount,
                extraCharges,
                discount,
                tax,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                total
        );
    }

    public static BigDecimal getDiscountRate(int rentalDays) {
        if (rentalDays >= MONTHLY_DISCOUNT_MIN_DAYS) {
            return MONTHLY_DISCOUNT_RATE;
        }
        if (rentalDays >= WEEKLY_DISCOUNT_MIN_DAYS) {
            return WEEKLY_DISCOUNT_RATE;
        }
        return BigDecimal.ZERO;
    }

    public static BigDecimal calculateLateFee(BigDecimal dailyRate, int lateDays) {
        if (lateDays <= 0) {
            return scale(BigDecimal.ZERO);
        }
        return scale(dailyRate.multiply(LATE_FEE_MULTIPLIER).multiply(BigDecimal.valueOf(lateDays)));
    }

    public static BigDecimal calculateCancellationFee(Booking booking, LocalDate cancellationDate) {
        if (cancellationDate.isBefore(booking.getStartDate())) {
            return scale(BigDecimal.ZERO);
        }
        return scale(booking.getPriceBreakdown().totalAmount().multiply(SAME_DAY_OR_LATE_CANCELLATION_RATE));
    }

    private static BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
