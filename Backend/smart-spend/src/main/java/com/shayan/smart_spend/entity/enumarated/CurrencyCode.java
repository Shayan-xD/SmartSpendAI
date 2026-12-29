package com.shayan.smart_spend.entity.enumarated;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Currencies a user can choose to see amounts in.
 *
 * <p>The choice only changes the symbol; stored amounts are never converted.</p>
 */
@Getter
@RequiredArgsConstructor
public enum CurrencyCode {
    PKR("Rs. "),
    USD("$"),
    EUR("€"),
    GBP("£"),
    AED("AED "),
    SAR("SAR "),
    INR("₹");

    /**
     * Text written directly before an amount, including a space where one is needed.
     */
    private final String prefix;
}
