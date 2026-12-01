package com.hcltech.a1.policy;

public interface FeePolicy {
    double calculate(int extraUnits);
    double calculate(int extraUnits, boolean isPriority); // Overloaded signature
}