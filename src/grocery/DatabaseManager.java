package grocery;

import java.io.*;
import java.util.*;

/**
 * DatabaseManager - handles all data storage using Java serialization files.
 * Data is saved in the 'data/' folder as .dat files.
 */
public class DatabaseManager {

    private static final String DATA_DIR   = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.dat";
    private static final String ITEMS_FILE = DATA_DIR + "items.dat";
    private static final String BILLS_FILE = DATA_DIR + "bills.dat";
    private static final String COUPONS_FILE = DATA_DIR + "coupons.dat";

    public DatabaseManager() {
        // Create data directory if it doesn't exist
        new File(DATA_DIR).mkdirs();
        initDefaults();
    }

    // ─────────────────────────────────────────────
    //  INITIALISE DEFAULT DATA
    // ─────────────────────────────────────────────
    private void initDefaults() {
        // Add default admin user if no users exist
        if (getAllUsers().isEmpty()) {
            addUser(new User("admin", "admin123", "Admin", true));
            addUser(new User("staff", "staff123", "Staff Member", false));
        }
        // Add sample grocery items
        if (getAllItems().isEmpty()) {
            addItem(new GroceryItem(1, "Rice (1 kg)",      "Grains",    45.00,  100, 20));
            addItem(new GroceryItem(2, "Wheat Flour (1kg)","Grains",    40.00,  80,  15));
            addItem(new GroceryItem(3, "Sugar (1 kg)",     "Essentials",42.00,  90,  20));
            addItem(new GroceryItem(4, "Salt (1 kg)",      "Essentials",18.00,  120, 30));
            addItem(new GroceryItem(5, "Milk (1 L)",       "Dairy",     55.00,  50,  10));
            addItem(new GroceryItem(6, "Butter (100g)",    "Dairy",     48.00,  40,  10));
            addItem(new GroceryItem(7, "Eggs (12 pcs)",    "Dairy",     72.00,  60,  15));
            addItem(new GroceryItem(8, "Tomatoes (1 kg)",  "Vegetables",30.00,  8,   10));
            addItem(new GroceryItem(9, "Onions (1 kg)",    "Vegetables",25.00,  70,  15));
            addItem(new GroceryItem(10,"Potatoes (1 kg)",  "Vegetables",22.00,  90,  15));
            addItem(new GroceryItem(11,"Cooking Oil (1 L)","Oils",      130.00, 45,  10));
            addItem(new GroceryItem(12,"Tea Powder (250g)","Beverages", 60.00,  55,  10));
        }
        // Add sample coupons
        if (getAllCoupons().isEmpty()) {
            addCoupon(new Coupon("SAVE10", 10.0, false)); // 10% off
            addCoupon(new Coupon("FLAT50", 50.0, true));  // ₹50 flat off
            addCoupon(new Coupon("SAVE20", 20.0, false)); // 20% off
        }
    }

    // ─────────────────────────────────────────────
    //  USER OPERATIONS
    // ─────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public List<User> getAllUsers() {
        return (List<User>) loadFromFile(USERS_FILE, new ArrayList<>());
    }

    public void addUser(User user) {
        List<User> users = getAllUsers();
        users.add(user);
        saveToFile(USERS_FILE, users);
    }

    public User authenticate(String username, String password) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) return u;
        }
        return null;
    }

    // ─────────────────────────────────────────────
    //  GROCERY ITEM OPERATIONS
    // ─────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public List<GroceryItem> getAllItems() {
        return (List<GroceryItem>) loadFromFile(ITEMS_FILE, new ArrayList<>());
    }

    public void addItem(GroceryItem item) {
        List<GroceryItem> items = getAllItems();
        items.add(item);
        saveToFile(ITEMS_FILE, items);
    }

    public void updateItem(GroceryItem updated) {
        List<GroceryItem> items = getAllItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == updated.getId()) {
                items.set(i, updated);
                break;
            }
        }
        saveToFile(ITEMS_FILE, items);
    }

    public void deleteItem(int id) {
        List<GroceryItem> items = getAllItems();
        items.removeIf(item -> item.getId() == id);
        saveToFile(ITEMS_FILE, items);
    }

    public int getNextItemId() {
        List<GroceryItem> items = getAllItems();
        return items.stream().mapToInt(GroceryItem::getId).max().orElse(0) + 1;
    }

    public List<GroceryItem> getLowStockItems() {
        List<GroceryItem> low = new ArrayList<>();
        for (GroceryItem item : getAllItems()) {
            if (item.getQuantity() <= item.getLowStockThreshold()) low.add(item);
        }
        return low;
    }

    public List<GroceryItem> searchItems(String query) {
        String q = query.toLowerCase();
        List<GroceryItem> results = new ArrayList<>();
        for (GroceryItem item : getAllItems()) {
            if (item.getName().toLowerCase().contains(q) ||
                item.getCategory().toLowerCase().contains(q)) {
                results.add(item);
            }
        }
        return results;
    }

    // ─────────────────────────────────────────────
    //  BILL OPERATIONS
    // ─────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Bill> getAllBills() {
        return (List<Bill>) loadFromFile(BILLS_FILE, new ArrayList<>());
    }

    public void saveBill(Bill bill) {
        List<Bill> bills = getAllBills();
        bills.add(bill);
        saveToFile(BILLS_FILE, bills);
        // Deduct stock
        for (CartItem ci : bill.getItems()) {
            List<GroceryItem> items = getAllItems();
            for (GroceryItem gi : items) {
                if (gi.getId() == ci.getItemId()) {
                    gi.setQuantity(gi.getQuantity() - ci.getQuantity());
                    break;
                }
            }
            saveToFile(ITEMS_FILE, items);
        }
    }

    public int getNextBillId() {
        List<Bill> bills = getAllBills();
        return bills.stream().mapToInt(Bill::getId).max().orElse(1000) + 1;
    }

    // ─────────────────────────────────────────────
    //  COUPON OPERATIONS
    // ─────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Coupon> getAllCoupons() {
        return (List<Coupon>) loadFromFile(COUPONS_FILE, new ArrayList<>());
    }

    public void addCoupon(Coupon coupon) {
        List<Coupon> coupons = getAllCoupons();
        coupons.add(coupon);
        saveToFile(COUPONS_FILE, coupons);
    }

    public void deleteCoupon(String code) {
        List<Coupon> coupons = getAllCoupons();
        coupons.removeIf(c -> c.getCode().equalsIgnoreCase(code));
        saveToFile(COUPONS_FILE, coupons);
    }

    public Coupon validateCoupon(String code) {
        for (Coupon c : getAllCoupons()) {
            if (c.getCode().equalsIgnoreCase(code)) return c;
        }
        return null;
    }

    // ─────────────────────────────────────────────
    //  FILE HELPERS
    // ─────────────────────────────────────────────
    private void saveToFile(String path, Object data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Error saving to " + path + ": " + e.getMessage());
        }
    }

    private Object loadFromFile(String path, Object defaultVal) {
        File f = new File(path);
        if (!f.exists()) return defaultVal;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return ois.readObject();
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
