package com.github.arsenmonets.service.unit;

import com.github.arsenmonets.repository.StoreRepository;
import com.github.arsenmonets.service.StoreService;
import com.github.arsenmonets.models.*;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class StoreServiceSimpleTest {

    @Mock
    private StoreRepository repo;
    private StoreService service;
    private User customer;
    private User seller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new StoreService(repo);
        customer = new User("cust", "h", "Customer");
        seller = new User("sell", "h", "Seller");
    }

    // --- HAPPY PATH (Успішні сценарії) ---

    @Test
    void browseReturnsList() {
        when(repo.getProducts()).thenReturn(List.of(new Product(1, "A", 10)));
        assertEquals(1, service.browseProducts().size());
    }

    @Test
    void findProductCaseInsensitive() {
        when(repo.getProducts()).thenReturn(List.of(new Product(1, "Laptop", 100)));
        assertNotNull(service.findProductByName("LAPTOP"));
    }

    @Test
    void addToCartSuccess() {
        when(repo.getProducts()).thenReturn(List.of(new Product(1, "Phone", 50)));
        service.addToCart(customer, "Phone");
        assertEquals(1, service.getCart(customer).size());
    }

    @Test
    void sellerAddsProductSuccessfully() {
        service.sellerAddProduct(seller, "Tablet", 200.0);
        verify(repo).addProduct(any(Product.class));
    }

    // --- NEGATIVE (Помилки та відмови) ---

    @Test
    void loginRedirectDefaultsToShopForNull() {
        assertEquals("/shop", service.getPostLoginRedirectPath(null));
    }

    @Test
    void addToCartFailsIfProductMissing() {
        when(repo.getProducts()).thenReturn(Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> service.addToCart(customer, "Ghost"));
    }

    @Test
    void checkoutFailsForSeller() {
        assertThrows(IllegalAccessError.class, () -> service.customerCheckout(seller, List.of(new Product(1, "A", 1))));
    }

    @Test
    void sellerAddProductNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> service.sellerAddProduct(seller, "Bad", -10.0));
    }

    @Test
    void viewOrdersFailsForCustomer() {
        assertThrows(IllegalAccessError.class, () -> service.sellerViewAllOrders(customer));
    }

    // --- BOUNDARIES (Межі) ---

    @Test
    void calculateTotalEmptyCart() {
        assertEquals(0.0, service.calculateCartTotal(Collections.emptyList()));
    }

    @Test
    void calculateTotalNullCart() {
        assertEquals(0.0, service.calculateCartTotal(null));
    }

    @Test
    void sellerAddProductMinPrice() {
        service.sellerAddProduct(seller, "Cheap", 0.01);
        verify(repo).addProduct(argThat(p -> p.getPrice() == 0.01));
    }

    // --- INTERACTIVE (Взаємодія) ---

    @Test
    void checkoutClearsCartInteraction() {
        Product p = new Product(1, "A", 10);
        when(repo.getProducts()).thenReturn(List.of(p));

        service.addToCart(customer, "A");
        service.customerCheckout(customer, service.getCart(customer));

        assertTrue(service.getCart(customer).isEmpty()); // Взаємодія внутрішнього стану
    }

    @Test
    void sellerDeleteCallsRepo() {
        service.sellerDeleteProduct(seller, 99);
        verify(repo).deleteProduct(99); // Перевірка прямого виклику репозиторію
    }
}