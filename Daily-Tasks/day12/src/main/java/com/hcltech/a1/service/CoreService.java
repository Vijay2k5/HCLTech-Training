package com.hcltech.a1.service;

import com.hcltech.a1.AppConstants;
import com.hcltech.a1.exception.DomainRuleException;
import com.hcltech.a1.exception.ValidationException;
import com.hcltech.a1.model.AccountHolder;
import com.hcltech.a1.model.Item;
import com.hcltech.a1.policy.FeePolicy;
import com.hcltech.a1.repository.CrudRepository;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class CoreService {
    private final CrudRepository<Item, String> itemRepo;
    private final CrudRepository<AccountHolder, String> holderRepo;
    private final FeePolicy feePolicy;

    private final Set<String> categories = new HashSet<>();      // Set: unique categories
    private final Queue<String> waitlist = new ArrayDeque<>();   // Queue: FIFO pending requests
    private final List<String> auditTrail = new ArrayList<>();   // List: chronological log

    public CoreService(CrudRepository<Item, String> itemRepo,
                       CrudRepository<AccountHolder, String> holderRepo,
                       FeePolicy feePolicy) {
        this.itemRepo = itemRepo;
        this.holderRepo = holderRepo;
        this.feePolicy = feePolicy;
    }

    // Flow 1: Master Data Registration
    public void createItem(Item item) {
        if (itemRepo.existsById(item.getId())) {
            throw new ValidationException("Duplicate Item ID: " + item.getId());
        }
        itemRepo.save(item);
        categories.add(item.getCategory());
        auditTrail.add("CREATED ITEM: " + item.describe());
    }

    public void createHolder(AccountHolder holder) {
        if (holderRepo.existsById(holder.getId())) {
            throw new ValidationException("Duplicate Holder ID: " + holder.getId());
        }
        holderRepo.save(holder);
        auditTrail.add("CREATED HOLDER: " + holder.describe());
    }

    // Flow 2A: Allocate / Issue
    public void allocateItem(String itemId, String holderId) throws DomainRuleException {
        Item item = itemRepo.findById(itemId)
                .orElseThrow(() -> new ValidationException("Item not found: " + itemId));
        AccountHolder holder = holderRepo.findById(holderId)
                .orElseThrow(() -> new ValidationException("Holder not found: " + holderId));

        if (!item.isAvailable()) {
            String ticket = holderId + " -> " + itemId;
            waitlist.offer(ticket);
            throw new DomainRuleException("Item unavailable. Queued in waitlist: " + ticket);
        }

        if (holder.getAssignedItemIds().size() >= AppConstants.MAX_ACTIVE_LIMIT) {
            throw new DomainRuleException("Active limit reached (" + AppConstants.MAX_ACTIVE_LIMIT + " max)");
        }

        item.setAvailable(false);
        holder.assignItem(itemId);
        auditTrail.add("ALLOCATED: " + itemId + " to " + holderId);
    }

    // Flow 2B: Release / Return + Fee Calculation
    public double releaseItem(String itemId, String holderId, int durationUnits) throws DomainRuleException {
        if (durationUnits < 0) {
            throw new ValidationException("Duration cannot be negative");
        }
        Item item = itemRepo.findById(itemId)
                .orElseThrow(() -> new ValidationException("Item not found: " + itemId));
        AccountHolder holder = holderRepo.findById(holderId)
                .orElseThrow(() -> new ValidationException("Holder not found: " + holderId));

        if (!holder.getAssignedItemIds().contains(itemId)) {
            throw new DomainRuleException("Holder " + holderId + " does not hold item " + itemId);
        }

        item.setAvailable(true);
        holder.releaseItem(itemId);

        int extraUnits = Math.max(0, durationUnits - AppConstants.FREE_DURATION_UNITS);
        double fee = feePolicy.calculate(extraUnits, holder.isPriorityMember());
        auditTrail.add(String.format("RELEASED: %s by %s (Fee: Rs. %.2f)", itemId, holderId, fee));
        return fee;
    }

    public List<Item> getSortedItems() {
        List<Item> items = itemRepo.findAll();
        items.sort(Comparator.comparing(Item::getCategory).thenComparing(Comparator.naturalOrder()));
        return items;
    }

    public Set<String> getCategories() { return Collections.unmodifiableSet(categories); }
    public List<String> getWaitlist() { return List.copyOf(waitlist); }
    public List<String> getAuditTrail() { return Collections.unmodifiableList(auditTrail); }
}