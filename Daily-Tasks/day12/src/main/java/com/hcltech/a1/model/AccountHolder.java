package com.hcltech.a1.model;

import com.hcltech.a1.exception.ValidationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccountHolder extends BaseEntity<String> {
    private final String fullName;
    private final boolean priorityMember;
    private final List<String> assignedItemIds = new ArrayList<>();

    public AccountHolder(String id, String fullName, boolean priorityMember) {
        super(id);
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name must not be blank");
        }
        this.fullName = fullName.trim();
        this.priorityMember = priorityMember;
    }

    public String getFullName() { return fullName; }
    public boolean isPriorityMember() { return priorityMember; }

    public List<String> getAssignedItemIds() {
        return Collections.unmodifiableList(assignedItemIds);
    }

    public void assignItem(String itemId) { assignedItemIds.add(itemId); }
    public void releaseItem(String itemId) { assignedItemIds.remove(itemId); }

    @Override
    public String describe() {
        return String.format("[%s] %s (Priority=%s, Active=%d)",
                getId(), fullName, priorityMember, assignedItemIds.size());
    }
}