# AI Code Review Note (Assessment 1)

## Snippet Generated via Copilot
```java
public List<String> getAssignedItemIds() {
    return assignedItemIds; // Flaw: leaks mutable internal list
}