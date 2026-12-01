package com.hcltech.a1.policy;

import com.hcltech.a1.AppConstants;

public class StandardFeePolicy implements FeePolicy {
    @Override
    public double calculate(int extraUnits) {
        return extraUnits > 0 ? extraUnits * AppConstants.BASE_RATE : 0.0;
    }

    @Override
    public double calculate(int extraUnits, boolean isPriority) {
        double base = calculate(extraUnits);
        return isPriority ? base * AppConstants.PRIORITY_DISCOUNT : base;
    }
}