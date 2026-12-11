# Day 23: AI Validation Log (Modern Java Streams + SQL)

## Part A: Java Stream Pipelines (3 Audits)

### 1. Delivered Revenue by Category
- **Requirement:** Compute total `DELIVERED` revenue per category sorted alphabetically by category name.
- **Initial AI-Generated Snippet (Flawed):**
  ```java
  Map<String, Double> totals = new HashMap<>();
  orders.stream()
        .filter(o -> o.status() == "DELIVERED")
        .forEach(o -> totals.merge(o.category(), o.amount().doubleValue(), Double::sum));