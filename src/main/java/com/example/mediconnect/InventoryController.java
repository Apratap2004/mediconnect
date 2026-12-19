package com.example.mediconnect;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class InventoryController {
    static final List<String> CATEGORIES = List.of("Medicine", "Equipment", "Lab Supplies", "Emergency Tools");
    private final InventoryItemRepository inventory;

    public InventoryController(InventoryItemRepository inventory) {
        this.inventory = inventory;
    }

    private void fillList(Model model) {
        List<InventoryItem> items = inventory.findAllByOrderByPurchaseDateDescIdDesc();
        BigDecimal total = items.stream().map(InventoryItem::getCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("today", LocalDate.now().toString());
    }

    /** Checks the form values and fills the item. Returns an error message, or null if all is fine. */
    private String apply(InventoryItem item, String name, String category, String quantity,
                         String cost, String vendor, String date) {
        name = name.trim();
        vendor = vendor.trim();
        if (name.isEmpty() || name.length() > 100) return "Item name is required (up to 100 characters).";
        if (!CATEGORIES.contains(category)) return "Please choose a category.";
        if (vendor.length() > 100) return "Vendor name must be 100 characters or fewer.";
        int q;
        BigDecimal c;
        LocalDate d;
        try {
            q = Integer.parseInt(quantity.trim());
            c = new BigDecimal(cost.trim());
            d = LocalDate.parse(date.trim());
        } catch (RuntimeException e) {
            return "Quantity, cost and date must be valid values.";
        }
        if (q < 0 || q > 1_000_000) return "Quantity must be between 0 and 1,000,000.";
        if (c.signum() < 0 || c.compareTo(new BigDecimal("100000000")) > 0) return "Cost must be 0 or more.";
        item.set(name, category, q, c.setScale(2, RoundingMode.HALF_UP), vendor, d);
        return null;
    }

    @GetMapping("/admin/inventory")
    public String list(Model model) {
        fillList(model);
        return "admin/inventory";
    }

    @PostMapping("/admin/inventory")
    public String add(@RequestParam String itemName, @RequestParam String category,
                      @RequestParam String quantity, @RequestParam String cost,
                      @RequestParam(defaultValue = "") String vendor, @RequestParam String purchaseDate,
                      Model model) {
        InventoryItem item = new InventoryItem();
        String error = apply(item, itemName, category, quantity, cost, vendor, purchaseDate);
        if (error != null) {
            fillList(model);
            model.addAttribute("error", error);
            return "admin/inventory";
        }
        inventory.save(item);
        return "redirect:/admin/inventory";
    }

    @GetMapping("/admin/inventory/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        InventoryItem item = inventory.findById(id).orElse(null);
        if (item == null) return "redirect:/admin/inventory";
        model.addAttribute("item", item);
        model.addAttribute("categories", CATEGORIES);
        return "admin/inventory-edit";
    }

    @PostMapping("/admin/inventory/{id}")
    public String update(@PathVariable Long id, @RequestParam String itemName, @RequestParam String category,
                         @RequestParam String quantity, @RequestParam String cost,
                         @RequestParam(defaultValue = "") String vendor, @RequestParam String purchaseDate,
                         Model model) {
        InventoryItem item = inventory.findById(id).orElse(null);
        if (item == null) return "redirect:/admin/inventory";
        String error = apply(item, itemName, category, quantity, cost, vendor, purchaseDate);
        if (error != null) {
            model.addAttribute("item", inventory.findById(id).orElse(item));
            model.addAttribute("categories", CATEGORIES);
            model.addAttribute("error", error);
            return "admin/inventory-edit";
        }
        inventory.save(item);
        return "redirect:/admin/inventory";
    }

    @PostMapping("/admin/inventory/{id}/delete")
    public String delete(@PathVariable Long id) {
        inventory.deleteById(id);
        return "redirect:/admin/inventory";
    }
}
