╔══════════════════════════════════════════════════════════════╗
║           GroceryPro - Grocery Management System             ║
║                   College Assignment Project                 ║
╚══════════════════════════════════════════════════════════════╝

PROJECT STRUCTURE
─────────────────
GrocerySystem/
├── src/
│   └── grocery/
│       ├── Main.java           ← Entry point (run this)
│       ├── DatabaseManager.java← Handles all data storage
│       ├── AppTheme.java       ← UI colors and styling
│       ├── LoginFrame.java     ← Login screen
│       ├── MainFrame.java      ← Main window + dashboard
│       ├── InventoryPanel.java ← Inventory management
│       ├── BillingPanel.java   ← Cart & billing
│       ├── CouponPanel.java    ← Coupon management
│       ├── User.java           ← User model
│       ├── GroceryItem.java    ← Product model
│       └── Models.java         ← CartItem, Bill, Coupon models
├── data/                       ← Auto-created, stores all data
├── run.bat                     ← Windows: double-click to run
├── run.sh                      ← Linux/Mac: run in terminal
└── README.txt                  ← This file

──────────────────────────────────────────────────────────────
STEP 1: INSTALL JAVA JDK
──────────────────────────────────────────────────────────────
You need Java JDK 11 or higher (NOT just JRE).

  Windows:
    1. Go to https://www.oracle.com/java/technologies/downloads/
    2. Download "JDK 21" for Windows (x64 Installer)
    3. Install it, then restart your PC
    4. Open Command Prompt and type: javac -version
       You should see: javac 21.x.x

  OR download free OpenJDK: https://adoptium.net/

──────────────────────────────────────────────────────────────
STEP 2: RUN THE PROJECT
──────────────────────────────────────────────────────────────

  Option A — Double-click (Windows):
    Just double-click "run.bat"

  Option B — Command Prompt / Terminal:
    1. Open Command Prompt (Windows) or Terminal (Mac/Linux)
    2. Navigate to the GrocerySystem folder:
         cd C:\path\to\GrocerySystem
    3. Run:
         Windows:  run.bat
         Mac/Linux: chmod +x run.sh && ./run.sh

  Option C — Manual compile & run:
    mkdir out
    javac -d out -sourcepath src src/grocery/*.java
    java -cp out grocery.Main

──────────────────────────────────────────────────────────────
STEP 3: LOGIN
──────────────────────────────────────────────────────────────
  Admin login:  username = admin    password = admin123
  Staff login:  username = staff    password = staff123

  Admin has access to: everything including coupons & delete
  Staff has access to: inventory view/add/edit and billing

──────────────────────────────────────────────────────────────
FEATURES
──────────────────────────────────────────────────────────────
  ✅ Login System (Admin & Staff roles)
  ✅ Dashboard with stats (total items, revenue, low stock)
  ✅ Inventory Management (Add / Edit / Delete items)
  ✅ Search items by name or category
  ✅ Change item price
  ✅ Low Stock Alerts (highlighted in yellow + dashboard)
  ✅ Billing / Cart system
  ✅ Coupon & Discount system (% off or flat ₹ off)
  ✅ Receipt generation after checkout
  ✅ Data persists between sessions (saved in data/ folder)
  ✅ 12 sample grocery items pre-loaded
  ✅ 3 sample coupons: SAVE10, FLAT50, SAVE20

──────────────────────────────────────────────────────────────
HOW DATA IS STORED
──────────────────────────────────────────────────────────────
  No external database needed! Data is saved as .dat files
  inside the data/ folder using Java serialization.
  - data/users.dat    → login accounts
  - data/items.dat    → grocery items/inventory
  - data/bills.dat    → billing history
  - data/coupons.dat  → discount coupons

  To reset all data: delete the data/ folder and restart.

──────────────────────────────────────────────────────────────
USING IN ECLIPSE / INTELLIJ IDEA
──────────────────────────────────────────────────────────────
  Eclipse:
    1. File → New → Java Project → name it "GrocerySystem"
    2. Copy the src/grocery/ folder into your project's src/
    3. Right-click Main.java → Run As → Java Application

  IntelliJ IDEA:
    1. File → Open → select the GrocerySystem folder
    2. Mark src/ as Sources Root (right-click → Mark Directory as)
    3. Right-click Main.java → Run 'Main.main()'
