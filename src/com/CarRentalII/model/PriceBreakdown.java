package com.CarRentalII.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable snapshot of the financial breakdown for a booking.
 */
public record PriceBreakdown(
        BigDecimal baseAmount,
        BigDecimal extraCharges,
        BigDecimal discount,
        BigDecimal tax,
        BigDecimal lateFee,
        BigDecimal cancellationFee,
        BigDecimal totalAmount
) {
    public PriceBreakdown {
        baseAmount = scale(baseAmount);
        extraCharges = scale(extraCharges);
        discount = scale(discount);
        tax = scale(tax);
        lateFee = scale(lateFee);
        cancellationFee = scale(cancellationFee);
        totalAmount = scale(totalAmount);
    }

    public BigDecimal subtotal() {
        return scale(baseAmount.add(extraCharges));
    }

    public BigDecimal refundAmountForCancellation() {
        BigDecimal refund = totalAmount.subtract(cancellationFee);
        return refund.signum() < 0 ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : scale(refund);
    }

    public PriceBreakdown withLateFee(BigDecimal newLateFee) {
        BigDecimal scaledLateFee = scale(newLateFee);
        BigDecimal newTotal = scale(subtotal().subtract(discount).add(tax).add(scaledLateFee));
        return new PriceBreakdown(baseAmount, extraCharges, discount, tax, scaledLateFee, cancellationFee, newTotal);
    }

    public PriceBreakdown withCancellationFee(BigDecimal newCancellationFee) {
        return new PriceBreakdown(baseAmount, extraCharges, discount, tax, lateFee, scale(newCancellationFee), totalAmount);
    }

    public static BigDecimal scale(BigDecimal value) {
        Objects.requireNonNull(value, "Monetary value cannot be null");
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
