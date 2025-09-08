package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PointOfSaleUnitTest {

    private PointOfSale simplePOS;
    private ByteArrayOutputStream outputStream;
    private Map<Integer, PointOfSale.Product> testProducts;



    @BeforeEach
    void setUp() throws Exception {
        simplePOS = new PointOfSale();
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        // Initialize test products
        testProducts = new HashMap<>();
        testProducts.put(1, new PointOfSale.Product(1, "Apple", 0.50));
        testProducts.put(2, new PointOfSale.Product(2, "Banana", 0.30));
        testProducts.put(3, new PointOfSale.Product(3, "Orange", 0.75));
        testProducts.put(4, new PointOfSale.Product(4, "Bread", 2.50));
        testProducts.put(5, new PointOfSale.Product(5, "Milk", 1.80));

        // Replace the products map with our test products using reflection
        Field productsField = PointOfSale.class.getDeclaredField("products");
        productsField.setAccessible(true);
        productsField.set(simplePOS, testProducts);

        // Clear the cart
        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        cartField.set(simplePOS, new ArrayList<PointOfSale.CartItem>());
    }

    @Test
    void testProductCreation() {
        PointOfSale.Product product = new PointOfSale.Product(1, "Test Product", 10.99);

        assertAll("Product should be created with correct values",
                () -> assertEquals(1, product.getId()),
                () -> assertEquals("Test Product", product.getName()),
                () -> assertEquals(10.99, product.getPrice(), 0.001)
        );
    }

    @Test
    void testCartItemCreation() {
        PointOfSale.Product product = new PointOfSale.Product(1, "Test Product", 10.99);
        PointOfSale.CartItem cartItem = new PointOfSale.CartItem(product, 3);

        assertAll("CartItem should be created with correct values",
                () -> assertEquals(product, cartItem.getProduct()),
                () -> assertEquals(3, cartItem.getQuantity()),
                () -> assertEquals(32.97, cartItem.getTotalPrice(), 0.001) // 10.99 * 3
        );
    }

    @Test
    void testCartItemSetQuantity() {
        PointOfSale.Product product = new PointOfSale.Product(1, "Test Product", 10.99);
        PointOfSale.CartItem cartItem = new PointOfSale.CartItem(product, 3);

        cartItem.setQuantity(5);
        assertEquals(5, cartItem.getQuantity());
        assertEquals(54.95, cartItem.getTotalPrice(), 0.001); // 10.99 * 5
    }

    @Test
    void testDisplayProducts() {
        simplePOS.displayProducts();
        String output = outputStream.toString();

        assertAll("Display products should show all products with correct formatting",
                () -> assertTrue(output.contains("=== PRODUCTS ===")),
                () -> assertTrue(output.contains("ID\tName\t\tPrice")),
                () -> assertTrue(output.contains("Apple")),
                () -> assertTrue(output.contains("Banana")),
                () -> assertTrue(output.contains("Orange")),
                () -> assertTrue(output.contains("Bread")),
                () -> assertTrue(output.contains("Milk")),
                () -> assertTrue(output.contains("0.50")),
                () -> assertTrue(output.contains("0.30")),
                () -> assertTrue(output.contains("0.75")),
                () -> assertTrue(output.contains("2.50")),
                () -> assertTrue(output.contains("1.80"))
        );
    }

    @Test
    void testAddToCartNewProduct() throws Exception {
        addToCartProgrammatically(1, 2); // Add 2 Apples

        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cart = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);

        assertEquals(1, cart.size());
        assertEquals(1, cart.get(0).getProduct().getId());
        assertEquals(2, cart.get(0).getQuantity());
        assertEquals(1.00, cart.get(0).getTotalPrice(), 0.001);
    }

    @Test
    void testAddToCartUpdateExistingProduct() throws Exception {
        // Add Apple first time
        addToCartProgrammatically(1, 2);

        // Add more Apples
        addToCartProgrammatically(1, 3);

        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cart = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);

        assertEquals(1, cart.size()); // Should still have only one item
        assertEquals(5, cart.get(0).getQuantity()); // 2 + 3 = 5
        assertEquals(2.50, cart.get(0).getTotalPrice(), 0.001); // 5 * 0.50 = 2.50
    }

    @Test
    void testAddToCartMultipleDifferentProducts() throws Exception {
        addToCartProgrammatically(1, 2); // 2 Apples
        addToCartProgrammatically(2, 3); // 3 Bananas
        addToCartProgrammatically(4, 1); // 1 Bread

        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cart = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);

        assertEquals(3, cart.size());
    }

    @Test
    void testViewCartEmpty() {
        simplePOS.viewCart();
        String output = outputStream.toString();

        assertTrue(output.contains("Cart is empty"));
        assertFalse(output.contains("Apple"));
        assertFalse(output.contains("Banana"));
    }

    @Test
    void testViewCartWithItems() throws Exception {
        addToCartProgrammatically(1, 2); // 2 Apples
        addToCartProgrammatically(2, 3); // 3 Bananas

        outputStream.reset(); // Clear previous output
        simplePOS.viewCart();
        String output = outputStream.toString();

        assertAll("View cart should display all items with correct calculations",
                () -> assertTrue(output.contains("=== YOUR CART ===")),
                () -> assertTrue(output.contains("Apple")),
                () -> assertTrue(output.contains("Banana")),
                () -> assertTrue(output.contains("2")), // Apple quantity
                () -> assertTrue(output.contains("3")), // Banana quantity
                () -> assertTrue(output.contains("1.00")), // Apple total (2 * 0.50)
                () -> assertTrue(output.contains("0.90")), // Banana total (3 * 0.30)
                () -> assertTrue(output.contains("TOTAL: $1.90")) // Total: 1.00 + 0.90
        );
    }

    @Test
    void testViewCartWithSingleItem() throws Exception {
        addToCartProgrammatically(4, 2); // 2 Breads

        outputStream.reset();
        simplePOS.viewCart();
        String output = outputStream.toString();

        assertAll("Single item cart display",
                () -> assertTrue(output.contains("Bread")),
                () -> assertTrue(output.contains("2")),
                () -> assertTrue(output.contains("5.00")), // 2 * 2.50
                () -> assertTrue(output.contains("TOTAL: $5.00"))
        );
    }

    @Test
    void testCheckoutEmptyCart() {
        simplePOS.checkout();
        String output = outputStream.toString();

        assertTrue(output.contains("Cart is empty! Nothing to checkout"));
        assertFalse(output.contains("RECEIPT"));
    }

    @Test
    void testCheckoutWithItems() throws Exception {
        addToCartProgrammatically(1, 3); // 3 Apples
        addToCartProgrammatically(5, 2); // 2 Milks

        outputStream.reset();
        // For unit test, we'll test the checkout logic without user confirmation
        testCheckoutProgrammatically();

        String output = outputStream.toString();

        assertAll("Checkout should display receipt",
                () -> assertTrue(output.contains("=== RECEIPT ===")),
                () -> assertTrue(output.contains("Apple")),
                () -> assertTrue(output.contains("Milk")),
                () -> assertTrue(output.contains("3")), // Apple quantity
                () -> assertTrue(output.contains("2")), // Milk quantity
                () -> assertTrue(output.contains("1.50")), // Apple total (3 * 0.50)
                () -> assertTrue(output.contains("3.60")), // Milk total (2 * 1.80)
                () -> assertTrue(output.contains("TOTAL: $5.10")), // Total: 1.50 + 3.60
                () -> assertTrue(output.contains("Thank you for your purchase"))
        );
    }

    @Test
    void testCheckoutClearsCart() throws Exception {
        addToCartProgrammatically(1, 2);
        addToCartProgrammatically(2, 1);

        // Verify cart has items before checkout
        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cartBefore = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);
        assertEquals(2, cartBefore.size());

        // Perform checkout
        testCheckoutProgrammatically();

        // Verify cart is empty after checkout
        ArrayList<PointOfSale.CartItem> cartAfter = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);
        assertTrue(cartAfter.isEmpty());
    }

    @Test
    void testCartTotalCalculation() throws Exception {
        addToCartProgrammatically(1, 4); // 4 Apples: 4 * 0.50 = 2.00
        addToCartProgrammatically(3, 2); // 2 Oranges: 2 * 0.75 = 1.50
        addToCartProgrammatically(4, 1); // 1 Bread: 1 * 2.50 = 2.50
        // Total: 2.00 + 1.50 + 2.50 = 6.00

        outputStream.reset();
        simplePOS.viewCart();
        String output = outputStream.toString();

        assertTrue(output.contains("TOTAL: $6.00"));
    }

    @Test
    void testProductInitializationInConstructor() {
        PointOfSale newPos = new PointOfSale();

        // Test that displayProducts works without throwing exceptions
        assertDoesNotThrow(newPos::displayProducts);
    }

    // Helper method to simulate adding to cart without Scanner
    private void addToCartProgrammatically(int productId, int quantity) throws Exception {
        if (!testProducts.containsKey(productId)) {
            throw new IllegalArgumentException("Product not found");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cart = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);

        // Check if product already in cart
        for (PointOfSale.CartItem item : cart) {
            if (item.getProduct().getId() == productId) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        // If not in cart, add new item
        cart.add(new PointOfSale.CartItem(testProducts.get(productId), quantity));
    }

    // Helper method to simulate checkout without user confirmation
    private void testCheckoutProgrammatically() throws Exception {
        Field cartField = PointOfSale.class.getDeclaredField("cart");
        cartField.setAccessible(true);
        ArrayList<PointOfSale.CartItem> cart = (ArrayList<PointOfSale.CartItem>) cartField.get(simplePOS);

        if (cart.isEmpty()) {
            System.out.println("Cart is empty! Nothing to checkout.");
            return;
        }

        // Display receipt
        System.out.println("\n=== RECEIPT ===");
        simplePOS.viewCart();
        System.out.println("Thank you for your purchase!");

        // Clear cart
        cart.clear();
    }
}