package org.example;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;



public class PointOfSale {
    private Map<Integer, Product> products;
    private ArrayList<CartItem> cart;
    private Scanner scanner;

    public PointOfSale() {
        products = new HashMap<>();
        cart = new ArrayList<>();
        scanner = new Scanner(System.in);
        
        // Initialize some products
        products.put(1, new Product(1, "Apple", 0.50));
        products.put(2, new Product(2, "Banana", 0.30));
        products.put(3, new Product(3, "Orange", 0.75));
        products.put(4, new Product(4, "Bread", 2.50));
        products.put(5, new Product(5, "Milk", 1.80));
    }

    public void displayProducts() {
        System.out.println("\n=== PRODUCTS ===");
        System.out.println("ID\tName\t\tPrice");
        System.out.println("----------------------------");
        for (Product product : products.values()) {
            System.out.printf("%d\t%-10s\t$%.2f%n", 
                product.getId(), product.getName(), product.getPrice());
        }
    }

    public void addToCart() {
        System.out.print("Enter product ID to add to cart: ");
        int id = scanner.nextInt();
        
        if (!products.containsKey(id)) {
            System.out.println("Product not found!");
            return;
        }
        
        System.out.print("Enter quantity: ");
        int quantity = scanner.nextInt();
        
        if (quantity <= 0) {
            System.out.println("Quantity must be positive!");
            return;
        }
        
        // Check if product already in cart
        for (CartItem item : cart) {
            if (item.getProduct().getId() == id) {
                item.setQuantity(item.getQuantity() + quantity);
                System.out.println("Updated quantity in cart.");
                return;
            }
        }
        
        // If not in cart, add new item
        cart.add(new CartItem(products.get(id), quantity));
        System.out.println("Product added to cart.");
    }

    public void viewCart() {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty!");
            return;
        }
        
        System.out.println("\n=== YOUR CART ===");
        System.out.println("Item\t\tQty\tPrice\tTotal");
        System.out.println("--------------------------------");
        
        double total = 0;
        for (CartItem item : cart) {
            Product product = item.getProduct();
            double itemTotal = item.getTotalPrice();
            total += itemTotal;
            
            System.out.printf("%-10s\t%d\t$%.2f\t$%.2f%n", 
                product.getName(), item.getQuantity(), product.getPrice(), itemTotal);
        }
        
        System.out.println("--------------------------------");
        System.out.printf("TOTAL: $%.2f%n", total);
    }

    public void checkout() {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty! Nothing to checkout.");
            return;
        }
        
        viewCart();
        
        System.out.print("\nProceed to checkout? (Y/N): ");
        String confirm = scanner.next();
        
        if (confirm.equalsIgnoreCase("Y")) {
            System.out.println("\n=== RECEIPT ===");
            viewCart();
            System.out.println("Thank you for your purchase!");
            cart.clear(); // Clear the cart after purchase
        } else {
            System.out.println("Checkout cancelled.");
        }
    }

    public void run() {
        boolean running = true;
        
        while (running) {
            System.out.println("\n=== SIMPLE POS SYSTEM ===");
            System.out.println("1. View Products");
            System.out.println("2. Add to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Checkout");
            System.out.println("5. Exit");
            System.out.print("Select an option: ");
            
            int choice = scanner.nextInt();
            
            switch (choice) {
                case 1:
                    displayProducts();
                    break;
                case 2:
                    addToCart();
                    break;
                case 3:
                    viewCart();
                    break;
                case 4:
                    checkout();
                    break;
                case 5:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option! Please try again.");
            }
        }
    }

    public static void main(String[] args) {
        PointOfSale pos = new PointOfSale();
        pos.run();
    }

    static class Product {
        private String name;
        private double price;
        private int id;

        public Product(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public int getId() {
            return id;
        }
    }

    static class CartItem {
        private Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getTotalPrice() {
            return product.getPrice() * quantity;
        }
    }
}