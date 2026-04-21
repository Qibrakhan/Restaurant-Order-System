import java.awt.*;
import java.awt.event.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

abstract class Item {
    protected String id;
    protected String name;
    protected double price;

    public Item(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public abstract String show();
}

class Food extends Item {
    protected String category;

    public Food(String id, String name, double price, String category) {
        super(id, name, price);
        this.category = category;
    }

    public String getCategory() { return category; }

    @Override
    public String show() {
        return id + ". " + name + " - ₹" + price;
    }
}

class Drink extends Item {
    protected boolean alcoholic;

    public Drink(String id, String name, double price, boolean alcoholic) {
        super(id, name, price);
        this.alcoholic = alcoholic;
    }

    public boolean isAlcoholic() { return alcoholic; }

    @Override
    public String show() {
        String tag = alcoholic ? "(Alcoholic)" : "(Non-Alcoholic)";
        return id + ". " + name + " " + tag + " - ₹" + price;
    }
}

class CartIt {
    private Item it;
    private int qty;

    public CartIt(Item it, int qty) {
        this.it = it;
        this.qty = qty;
    }

    public double subTot() { return it.getPrice() * qty; }
    public Item getIt() { return it; }
    public int getQty() { return qty; }
    public void setQty(int q) { this.qty = q; }

    @Override
    public String toString() {
        return it.getId() + ". " + it.getName() + " x " + qty + " = ₹" + subTot();
    }
}

interface Disc {
    double apply(double total, Map<String, CartIt> cart);
    String getName();
}

class NoDisc implements Disc {
    public double apply(double total, Map<String, CartIt> cart) { return 0; }
    public String getName() { return "No Discount"; }
}

class PercDisc implements Disc {
    private double per;
    public PercDisc(double per) { this.per = per; }
    public double apply(double total, Map<String, CartIt> cart) { return total * per / 100; }
    public String getName() { return per + "% Off"; }
}

class FixDisc implements Disc {
    private double amt;
    public FixDisc(double amt) { this.amt = amt; }
    public double apply(double total, Map<String, CartIt> cart) { return Math.min(total, amt); }
    public String getName() { return "₹" + amt + " Off"; }
}

class BogoDisc implements Disc {
    public double apply(double total, Map<String, CartIt> cart) {
        double bakerySubtotal = 0;
        for (CartIt c : cart.values()) {
            if (c.getIt() instanceof Food && ((Food) c.getIt()).getCategory().equals("Bakery")) {
                bakerySubtotal += c.subTot();
            }
        }
        return bakerySubtotal * 0.5;
    }
    public String getName() { return "Buy 1 Get 1 on Bakery Items"; }
}

class WeekendDisc implements Disc {
    public double apply(double total, Map<String, CartIt> cart) { return total * 0.20; }
    public String getName() { return "Weekend Special 20% Off"; }
}

public class LushAndCrustGUI extends Frame {
    // Lavender Purple Theme Colors
    private static final Color LIGHT_LAVENDER = new Color(230, 230, 250);
    private static final Color MEDIUM_LAVENDER = new Color(147, 112, 219);
    private static final Color DARK_LAVENDER = new Color(106, 90, 205);
    private static final Color PALE_LAVENDER = new Color(245, 240, 255);
    private static final Color BUTTON_LAVENDER = new Color(200, 180, 230);
    
    private List<Item> menu = new ArrayList<>();
    private Map<String, CartIt> cart = new HashMap<>();
    
    private Panel mainPanel;
    private CardLayout cardLayout;
    
    public LushAndCrustGUI() {
        super("Lush & Crust Restaurant");
        makeMenu();
        setupGUI();
    }
    
    private void setupGUI() {
        setSize(900, 700);
        setLayout(new BorderLayout());
        setBackground(PALE_LAVENDER);
        
        // Header
        Panel headerPanel = new Panel();
        headerPanel.setBackground(MEDIUM_LAVENDER);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        Label titleLabel = new Label("*** LUSH & CRUST ***");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new Panel(cardLayout);
        mainPanel.setBackground(PALE_LAVENDER);
        
        mainPanel.add(createMainMenuPanel(), "MAIN");
        mainPanel.add(createFoodCategoryPanel(), "FOOD_CATEGORY");
        mainPanel.add(createDrinkTypePanel(), "DRINK_TYPE");
        mainPanel.add(createCartPanel(), "CART");
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Window close handler
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });
        
        setVisible(true);
    }
    
    private Panel createMainMenuPanel() {
        Panel panel = new Panel();
        panel.setBackground(PALE_LAVENDER);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        Label welcomeLabel = new Label("Welcome! What would you like to do?");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(DARK_LAVENDER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        
        Button addFoodBtn = createStyledButton("[ FOOD ] Browse Food Menu");
        addFoodBtn.addActionListener(e -> cardLayout.show(mainPanel, "FOOD_CATEGORY"));
        panel.add(addFoodBtn, gbc);
        
        gbc.gridy = 2;
        Button addDrinkBtn = createStyledButton("[ DRINKS ] Browse Drinks Menu");
        addDrinkBtn.addActionListener(e -> cardLayout.show(mainPanel, "DRINK_TYPE"));
        panel.add(addDrinkBtn, gbc);
        
        gbc.gridy = 3;
        Button viewCartBtn = createStyledButton("[ CART ] View Cart");
        viewCartBtn.addActionListener(e -> {
            mainPanel.add(createCartPanel(), "CART");
            cardLayout.show(mainPanel, "CART");
        });
        panel.add(viewCartBtn, gbc);
        
        gbc.gridy = 4;
        Button checkoutBtn = createStyledButton("[ PAY ] Checkout");
        checkoutBtn.addActionListener(e -> showCheckout());
        panel.add(checkoutBtn, gbc);
        
        gbc.gridy = 5;
        Button exitBtn = createStyledButton("[ X ] Exit");
        exitBtn.setBackground(new Color(255, 150, 150));
        exitBtn.addActionListener(e -> {
            Dialog confirmDialog = new Dialog(this, "Confirm Exit", true);
            confirmDialog.setLayout(new FlowLayout());
            confirmDialog.setSize(300, 120);
            confirmDialog.setBackground(PALE_LAVENDER);
            
            Label msg = new Label("Are you sure you want to exit?");
            msg.setFont(new Font("Arial", Font.PLAIN, 14));
            confirmDialog.add(msg);
            
            Button yesBtn = createSmallButton("Yes");
            yesBtn.addActionListener(ev -> System.exit(0));
            confirmDialog.add(yesBtn);
            
            Button noBtn = createSmallButton("No");
            noBtn.addActionListener(ev -> confirmDialog.dispose());
            confirmDialog.add(noBtn);
            
            confirmDialog.setLocationRelativeTo(this);
            confirmDialog.setVisible(true);
        });
        panel.add(exitBtn, gbc);
        
        return panel;
    }
    
    private Panel createFoodCategoryPanel() {
        Panel panel = new Panel();
        panel.setBackground(PALE_LAVENDER);
        panel.setLayout(new BorderLayout());
        
        Label titleLabel = new Label("Select Food Category");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        Panel categoryPanel = new Panel();
        categoryPanel.setBackground(PALE_LAVENDER);
        categoryPanel.setLayout(new GridLayout(5, 2, 10, 10));
        
        String[] categories = {"Italian", "Indian", "Korean", "Chinese", "Japanese", 
                              "French", "American", "Middle Eastern", "Bakery"};
        
        for (String category : categories) {
            Button btn = createStyledButton(category);
            btn.addActionListener(e -> showFoodItems(category));
            categoryPanel.add(btn);
        }
        
        panel.add(categoryPanel, BorderLayout.CENTER);
        
        Button backBtn = createStyledButton("<< Back to Main Menu");
        backBtn.setBackground(LIGHT_LAVENDER);
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(backBtn);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN"));
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private Panel createDrinkTypePanel() {
        Panel panel = new Panel();
        panel.setBackground(PALE_LAVENDER);
        panel.setLayout(new BorderLayout());
        
        Label titleLabel = new Label("Select Drink Type");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        Panel typePanel = new Panel();
        typePanel.setBackground(PALE_LAVENDER);
        typePanel.setLayout(new GridLayout(2, 1, 10, 20));
        
        Button nonAlcBtn = createStyledButton("[ * ] Non-Alcoholic Drinks");
        nonAlcBtn.addActionListener(e -> showDrinkItems(false));
        typePanel.add(nonAlcBtn);
        
        Button alcBtn = createStyledButton("[ ** ] Alcoholic Drinks");
        alcBtn.addActionListener(e -> showDrinkItems(true));
        typePanel.add(alcBtn);
        
        panel.add(typePanel, BorderLayout.CENTER);
        
        Button backBtn = createStyledButton("<< Back to Main Menu");
        backBtn.setBackground(LIGHT_LAVENDER);
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(backBtn);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN"));
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void showFoodItems(String category) {
        Dialog dialog = new Dialog(this, category + " Menu", true);
        dialog.setSize(600, 500);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label titleLabel = new Label(category + " Items");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        dialog.add(titleLabel, BorderLayout.NORTH);
        
        Panel itemsPanel = new Panel();
        itemsPanel.setBackground(PALE_LAVENDER);
        itemsPanel.setLayout(new GridLayout(0, 1, 5, 5));
        
        for (Item item : menu) {
            if (item instanceof Food && ((Food) item).getCategory().equals(category)) {
                Panel itemPanel = new Panel();
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                
                Label itemLabel = new Label(item.show());
                itemLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                itemPanel.add(itemLabel);
                
                Label qtyLabel = new Label("Qty:");
                itemPanel.add(qtyLabel);
                
                TextField qtyField = new TextField("1", 3);
                itemPanel.add(qtyField);
                
                Button addBtn = createSmallButton("Add to Cart");
                addBtn.addActionListener(e -> {
                    try {
                        int qty = Integer.parseInt(qtyField.getText());
                        if (qty > 0) {
                            addToCart(item, qty);
                            showMessage("Added " + item.getName() + " to cart!");
                        } else {
                            showMessage("Quantity must be positive!");
                        }
                    } catch (NumberFormatException ex) {
                        showMessage("Please enter a valid quantity!");
                    }
                });
                itemPanel.add(addBtn);
                
                itemsPanel.add(itemPanel);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.add(itemsPanel);
        dialog.add(scrollPane, BorderLayout.CENTER);
        
        Button closeBtn = createStyledButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(closeBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showDrinkItems(boolean alcoholic) {
        String type = alcoholic ? "Alcoholic" : "Non-Alcoholic";
        Dialog dialog = new Dialog(this, type + " Drinks", true);
        dialog.setSize(600, 500);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label titleLabel = new Label(type + " Drinks");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        dialog.add(titleLabel, BorderLayout.NORTH);
        
        Panel itemsPanel = new Panel();
        itemsPanel.setBackground(PALE_LAVENDER);
        itemsPanel.setLayout(new GridLayout(0, 1, 5, 5));
        
        for (Item item : menu) {
            if (item instanceof Drink && ((Drink) item).isAlcoholic() == alcoholic) {
                Panel itemPanel = new Panel();
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                
                Label itemLabel = new Label(item.show());
                itemLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                itemPanel.add(itemLabel);
                
                Label qtyLabel = new Label("Qty:");
                itemPanel.add(qtyLabel);
                
                TextField qtyField = new TextField("1", 3);
                itemPanel.add(qtyField);
                
                Button addBtn = createSmallButton("Add to Cart");
                addBtn.addActionListener(e -> {
                    try {
                        int qty = Integer.parseInt(qtyField.getText());
                        if (qty > 0) {
                            addToCart(item, qty);
                            showMessage("Added " + item.getName() + " to cart!");
                        } else {
                            showMessage("Quantity must be positive!");
                        }
                    } catch (NumberFormatException ex) {
                        showMessage("Please enter a valid quantity!");
                    }
                });
                itemPanel.add(addBtn);
                
                itemsPanel.add(itemPanel);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.add(itemsPanel);
        dialog.add(scrollPane, BorderLayout.CENTER);
        
        Button closeBtn = createStyledButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(closeBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private Panel createCartPanel() {
        Panel panel = new Panel();
        panel.setBackground(PALE_LAVENDER);
        panel.setLayout(new BorderLayout());
        
        Label titleLabel = new Label("[ CART ] Your Cart");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        if (cart.isEmpty()) {
            Label emptyLabel = new Label("Your cart is empty!");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            emptyLabel.setAlignment(Label.CENTER);
            panel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            Panel itemsPanel = new Panel();
            itemsPanel.setBackground(PALE_LAVENDER);
            itemsPanel.setLayout(new GridLayout(0, 1, 5, 5));
            
            double total = 0;
            for (CartIt cartItem : cart.values()) {
                Panel itemPanel = new Panel();
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                
                Label itemLabel = new Label(cartItem.toString());
                itemLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                itemPanel.add(itemLabel);
                
                Button updateBtn = createSmallButton("Update");
                updateBtn.addActionListener(e -> updateQuantity(cartItem));
                itemPanel.add(updateBtn);
                
                Button removeBtn = createSmallButton("Remove");
                removeBtn.setBackground(new Color(255, 150, 150));
                removeBtn.addActionListener(e -> {
                    cart.remove(cartItem.getIt().getId());
                    mainPanel.add(createCartPanel(), "CART");
                    cardLayout.show(mainPanel, "CART");
                    showMessage("Item removed from cart!");
                });
                itemPanel.add(removeBtn);
                
                itemsPanel.add(itemPanel);
                total += cartItem.subTot();
            }
            
            Panel totalPanel = new Panel();
            totalPanel.setBackground(LIGHT_LAVENDER);
            Label totalLabel = new Label("Subtotal: ₹" + String.format("%.2f", total));
            totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
            totalLabel.setForeground(DARK_LAVENDER);
            totalPanel.add(totalLabel);
            itemsPanel.add(totalPanel);
            
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.add(itemsPanel);
            panel.add(scrollPane, BorderLayout.CENTER);
        }
        
        Button backBtn = createStyledButton("<< Back to Main Menu");
        backBtn.setBackground(LIGHT_LAVENDER);
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(backBtn);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN"));
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void updateQuantity(CartIt cartItem) {
        Dialog dialog = new Dialog(this, "Update Quantity", true);
        dialog.setSize(300, 150);
        dialog.setLayout(new FlowLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label label = new Label("New quantity for " + cartItem.getIt().getName() + ":");
        dialog.add(label);
        
        TextField qtyField = new TextField(String.valueOf(cartItem.getQty()), 5);
        dialog.add(qtyField);
        
        Button updateBtn = createSmallButton("Update");
        updateBtn.addActionListener(e -> {
            try {
                int newQty = Integer.parseInt(qtyField.getText());
                if (newQty > 0) {
                    cartItem.setQty(newQty);
                    mainPanel.add(createCartPanel(), "CART");
                    cardLayout.show(mainPanel, "CART");
                    dialog.dispose();
                    showMessage("Quantity updated!");
                } else {
                    showMessage("Quantity must be positive!");
                }
            } catch (NumberFormatException ex) {
                showMessage("Please enter a valid quantity!");
            }
        });
        dialog.add(updateBtn);
        
        Button cancelBtn = createSmallButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.add(cancelBtn);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showCheckout() {
        if (cart.isEmpty()) {
            showMessage("Your cart is empty! Please add items first.");
            return;
        }
        
        double total = 0;
        for (CartIt c : cart.values()) {
            total += c.subTot();
        }
        
        // Check for all available offers
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        boolean hasBakery = cart.values().stream()
                .anyMatch(c -> c.getIt() instanceof Food && ((Food) c.getIt()).getCategory().equals("Bakery"));
        
        // Find best discount
        Disc bestDiscount = new NoDisc();
        double maxDiscountAmount = 0.0;
        
        if (total > 1500) {
            Disc d = new PercDisc(10);
            double amt = d.apply(total, cart);
            if (amt > maxDiscountAmount) {
                maxDiscountAmount = amt;
                bestDiscount = d;
            }
        }
        if (total > 2000) {
            Disc d = new FixDisc(200);
            double amt = d.apply(total, cart);
            if (amt > maxDiscountAmount) {
                maxDiscountAmount = amt;
                bestDiscount = d;
            }
        }
        
        if (today == DayOfWeek.SATURDAY || today == DayOfWeek.SUNDAY) {
            Disc d = new WeekendDisc();
            double amt = d.apply(total, cart);
            if (amt > maxDiscountAmount) {
                maxDiscountAmount = amt;
                bestDiscount = d;
            }
        }
        
        if (hasBakery) {
            Disc d = new BogoDisc();
            double amt = d.apply(total, cart);
            if (amt > maxDiscountAmount) {
                maxDiscountAmount = amt;
                bestDiscount = d;
            }
        }
        
        double finalAmount = total - maxDiscountAmount;
        
        // Show checkout dialog
        Dialog dialog = new Dialog(this, "Checkout", true);
        dialog.setSize(550, 550);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label titleLabel = new Label("[ $ ] Checkout Summary");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        dialog.add(titleLabel, BorderLayout.NORTH);
        
        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setBackground(Color.WHITE);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        StringBuilder summary = new StringBuilder();
        summary.append("\n========== YOUR ORDER ==========\n\n");
        for (CartIt c : cart.values()) {
            summary.append(c.toString()).append("\n");
        }
        summary.append("\n================================\n");
        summary.append("Subtotal: ₹").append(String.format("%.2f", total)).append("\n\n");
        
        // Show all available offers
        summary.append("===== AVAILABLE OFFERS =====\n\n");
        
        // Check for 10% Off
        if (total > 1500) {
            summary.append("✓ 10% Off on orders over ₹1500\n");
            summary.append("  (APPLIED)\n\n");
        } else {
            summary.append("✗ 10% Off on orders over ₹1500\n");
            summary.append("  (Add ₹").append(String.format("%.2f", 1500.01 - total)).append(" more to avail)\n\n");
        }
        
        // Check for Flat 200 Off
        if (total > 2000) {
            summary.append("✓ ₹200 Off on orders over ₹2000\n");
            summary.append("  (APPLIED)\n\n");
        } else {
            summary.append("✗ ₹200 Off on orders over ₹2000\n");
            summary.append("  (Add ₹").append(String.format("%.2f", 2000.01 - total)).append(" more to avail)\n\n");
        }
        
        // Check for Weekend Discount
        if (today == DayOfWeek.SATURDAY || today == DayOfWeek.SUNDAY) {
            summary.append("✓ Weekend Special 20% Off\n");
            summary.append("  (APPLIED)\n\n");
        } else {
            summary.append("✗ Weekend Special 20% Off\n");
            summary.append("  (Only available on Sat & Sun)\n\n");
        }
        
        // Check for BOGO on Bakery items
        if (hasBakery) {
            summary.append("✓ Buy 1 Get 1 on Bakery Items\n");
            summary.append("  (APPLIED)\n\n");
        } else {
            summary.append("✗ Buy 1 Get 1 on Bakery Items\n");
            summary.append("  (Add a Bakery item to avail)\n\n");
        }
        
        summary.append("============================\n\n");
        summary.append("Best Offer: ").append(bestDiscount.getName()).append("\n");
        summary.append("Your Savings: -₹").append(String.format("%.2f", maxDiscountAmount)).append("\n");
        summary.append("================================\n");
        summary.append("FINAL AMOUNT: ₹").append(String.format("%.2f", finalAmount)).append("\n");
        summary.append("================================\n");
        
        summaryArea.setText(summary.toString());
        dialog.add(summaryArea, BorderLayout.CENTER);
        
        Panel buttonPanel = new Panel();
        buttonPanel.setBackground(PALE_LAVENDER);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        Button confirmBtn = createStyledButton("[OK] Confirm Payment");
        confirmBtn.setPreferredSize(new Dimension(180, 40));
        confirmBtn.addActionListener(e -> {
            cart.clear();
            dialog.dispose();
            showFinalBill(summary.toString());
        });
        buttonPanel.add(confirmBtn);
        
        Button cancelBtn = createStyledButton("[ X ] Cancel");
        cancelBtn.setPreferredSize(new Dimension(180, 40));
        cancelBtn.setBackground(new Color(255, 150, 150));
        cancelBtn.addActionListener(e -> {
            dialog.dispose();
            showMessage("Checkout cancelled. Your cart is saved.");
        });
        buttonPanel.add(cancelBtn);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showFinalBill(String billText) {
        Dialog dialog = new Dialog(this, "Payment Successful", true);
        dialog.setSize(500, 450);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label titleLabel = new Label("*** Thank You! ***");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(DARK_LAVENDER);
        titleLabel.setAlignment(Label.CENTER);
        dialog.add(titleLabel, BorderLayout.NORTH);
        
        TextArea billArea = new TextArea();
        billArea.setEditable(false);
        billArea.setBackground(Color.WHITE);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        billArea.setText(billText + "\n*** Payment Successful! ***\n\nThank you for dining at Lush & Crust!\nWe hope to serve you again soon!");
        dialog.add(billArea, BorderLayout.CENTER);
        
        Button okBtn = createStyledButton("OK");
        okBtn.addActionListener(e -> {
            dialog.dispose();
            cardLayout.show(mainPanel, "MAIN");
        });
        Panel bottomPanel = new Panel();
        bottomPanel.setBackground(PALE_LAVENDER);
        bottomPanel.add(okBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void addToCart(Item item, int qty) {
        if (cart.containsKey(item.getId())) {
            CartIt c = cart.get(item.getId());
            c.setQty(c.getQty() + qty);
        } else {
            cart.put(item.getId(), new CartIt(item, qty));
        }
    }
    
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setSize(350, 120);
        dialog.setLayout(new FlowLayout());
        dialog.setBackground(PALE_LAVENDER);
        
        Label label = new Label(message);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        dialog.add(label);
        
        Button okBtn = createSmallButton("OK");
        okBtn.addActionListener(e -> dialog.dispose());
        dialog.add(okBtn);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private Button createStyledButton(String label) {
        Button button = new Button(label);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(BUTTON_LAVENDER);
        button.setForeground(DARK_LAVENDER);
        button.setPreferredSize(new Dimension(300, 45));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(MEDIUM_LAVENDER);
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_LAVENDER);
                button.setForeground(DARK_LAVENDER);
            }
        });
        
        return button;
    }
    
    private Button createSmallButton(String label) {
        Button button = new Button(label);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setBackground(BUTTON_LAVENDER);
        button.setForeground(DARK_LAVENDER);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(MEDIUM_LAVENDER);
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_LAVENDER);
                button.setForeground(DARK_LAVENDER);
            }
        });
        
        return button;
    }
    
    private void makeMenu() {
        menu.add(new Food("1", "Spaghetti Carbonara", 350, "Italian"));
        menu.add(new Food("2", "Margherita Pizza", 400, "Italian"));
        menu.add(new Food("3", "Caprese Salad", 250, "Italian"));
        menu.add(new Food("4", "Lasagna", 420, "Italian"));
        menu.add(new Food("5", "Butter Chicken", 320, "Indian"));
        menu.add(new Food("6", "Paneer Tikka Masala", 280, "Indian"));
        menu.add(new Food("7", "Veg Samosa", 120, "Indian"));
        menu.add(new Food("8", "Chicken Biryani", 350, "Indian"));
        menu.add(new Food("9", "Veg Biryani", 300, "Indian"));
        menu.add(new Food("10", "Kimchi Jjigae", 300, "Korean"));
        menu.add(new Food("11", "Korean Fried Chicken", 350, "Korean"));
        menu.add(new Food("12", "Chow Mein", 260, "Chinese"));
        menu.add(new Food("13", "Dumplings", 200, "Chinese"));
        menu.add(new Food("14", "Sushi Platter", 450, "Japanese"));
        menu.add(new Food("15", "Ramen Bowl", 320, "Japanese"));
        menu.add(new Food("16", "Baguette Sandwich", 220, "French"));
        menu.add(new Food("17", "Crème Brûlée", 270, "French"));
        menu.add(new Food("18", "Cheeseburger", 300, "American"));
        menu.add(new Food("19", "Fries", 120, "American"));
        menu.add(new Food("20", "Hot Dog", 200, "American"));
        menu.add(new Food("21", "Shawarma Roll", 240, "Middle Eastern"));
        menu.add(new Food("22", "Falafel Plate", 230, "Middle Eastern"));
        menu.add(new Food("23", "Strawberry Cupcake", 150, "Bakery"));
        menu.add(new Food("24", "Glazed Donut", 130, "Bakery"));
        menu.add(new Food("25", "Choco Chip Cookie", 100, "Bakery"));
        menu.add(new Food("26", "Rainbow Cake Slice", 180, "Bakery"));
        menu.add(new Drink("27", "Coffee", 90, false));
        menu.add(new Drink("28", "Green Tea", 110, false));
        menu.add(new Drink("29", "Iced Cola", 80, false));
        menu.add(new Drink("30", "Mango Smoothie", 150, false));
        menu.add(new Drink("31", "Virgin Mojito", 180, false));
        menu.add(new Drink("32", "Red Wine Glass", 500, true));
        menu.add(new Drink("33", "Draft Beer", 250, true));
        menu.add(new Drink("34", "Martini", 400, true));
        menu.add(new Drink("35", "Margarita", 420, true));
        menu.add(new Drink("36", "Whiskey Sour", 450, true));
        menu.add(new Drink("37", "Champagne Glass", 600, true));
    }
    
    public static void main(String[] args) {
        new LushAndCrustGUI();
    }
}
