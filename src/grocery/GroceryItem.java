package grocery;
import java.io.Serializable;

public class GroceryItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int    id, quantity, lowStockThreshold;
    private String name, category;
    private double price;

    public GroceryItem(int id, String name, String category, double price, int quantity, int lowStockThreshold) {
        this.id = id; this.name = name; this.category = category;
        this.price = price; this.quantity = quantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int    getId()                 { return id; }
    public String getName()               { return name; }
    public String getCategory()           { return category; }
    public double getPrice()              { return price; }
    public int    getQuantity()           { return quantity; }
    public int    getLowStockThreshold()  { return lowStockThreshold; }

    public void setName(String n)         { name = n; }
    public void setCategory(String c)     { category = c; }
    public void setPrice(double p)        { price = p; }
    public void setQuantity(int q)        { quantity = q; }
    public void setLowStockThreshold(int t){ lowStockThreshold = t; }

    public boolean isLowStock()           { return quantity <= lowStockThreshold; }

    @Override public String toString()    { return name; }
}
