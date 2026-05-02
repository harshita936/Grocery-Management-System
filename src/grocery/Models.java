package grocery;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// ═══════════════════════════════════════════════
//  CART ITEM
// ═══════════════════════════════════════════════
class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int itemId, quantity;
    private String itemName;
    private double unitPrice;

    public CartItem(int itemId, String itemName, double unitPrice, int quantity) {
        this.itemId = itemId; this.itemName = itemName;
        this.unitPrice = unitPrice; this.quantity = quantity;
    }

    public int    getItemId()    { return itemId; }
    public String getItemName()  { return itemName; }
    public double getUnitPrice() { return unitPrice; }
    public int    getQuantity()  { return quantity; }
    public void   setQuantity(int q) { quantity = q; }
    public double getSubtotal()  { return unitPrice * quantity; }
}

// ═══════════════════════════════════════════════
//  BILL
// ═══════════════════════════════════════════════
class Bill implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private List<CartItem> items;
    private double subtotal, discount, total;
    private String couponUsed, dateTime, cashierName;

    public Bill(int id, List<CartItem> items, double subtotal,
                double discount, double total, String couponUsed, String cashierName) {
        this.id = id; this.items = items;
        this.subtotal = subtotal; this.discount = discount;
        this.total = total; this.couponUsed = couponUsed;
        this.cashierName = cashierName;
        this.dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public int           getId()          { return id; }
    public List<CartItem> getItems()      { return items; }
    public double        getSubtotal()    { return subtotal; }
    public double        getDiscount()    { return discount; }
    public double        getTotal()       { return total; }
    public String        getCouponUsed()  { return couponUsed; }
    public String        getDateTime()    { return dateTime; }
    public String        getCashierName() { return cashierName; }
}

// ═══════════════════════════════════════════════
//  COUPON
// ═══════════════════════════════════════════════
class Coupon implements Serializable {
    private static final long serialVersionUID = 1L;
    private String  code;
    private double  value;      // percentage or flat amount
    private boolean isFlatDiscount; // true = flat ₹ off, false = % off

    public Coupon(String code, double value, boolean isFlatDiscount) {
        this.code = code; this.value = value; this.isFlatDiscount = isFlatDiscount;
    }

    public String  getCode()            { return code; }
    public double  getValue()           { return value; }
    public boolean isFlatDiscount()     { return isFlatDiscount; }

    public double  applyDiscount(double subtotal) {
        if (isFlatDiscount) return Math.min(value, subtotal);
        return subtotal * (value / 100.0);
    }

    public String  getDescription() {
        return isFlatDiscount ? "₹" + (int)value + " flat off" : (int)value + "% off";
    }
}
