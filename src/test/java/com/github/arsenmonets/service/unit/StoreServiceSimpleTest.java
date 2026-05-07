package com.github.arsenmonets.service.unit;

import com.github.arsenmonets.repository.StoreRepository;
import com.github.arsenmonets.service.StoreService;
import com.github.arsenmonets.models.*;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StoreServiceSimpleTest {
    @Mock
    private StoreRepository repo;
    private StoreService service;
    private User customer;
    private User seller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new StoreService(repo);
        customer = new User("c", "h", "Customer");
        seller = new User("s", "h", "Seller");
    }

    @Test
    void browseOk() {
        when(repo.getProducts()).thenReturn(List.of(new Product("P", 10)));
        assertEquals(1, service.browseProducts().size());
    }

    @Test
    void findProductInsensitive() {
        when(repo.getProducts()).thenReturn(List.of(new Product("Apple", 10)));
        assertNotNull(service.findProductByName("apple"));
    }

    @Test
    void addToCartSuccess() {
        when(repo.getProducts()).thenReturn(List.of(new Product("P", 10)));
        service.addToCart(customer, "P");
        assertEquals(1, service.getCart(customer).size());
    }

    @Test
    void sellerAddProductOk() {
        service.sellerAddProduct(seller, "New", 50.0);
        verify(repo).addProduct(any(Product.class));
    }

    @Test
    void checkoutFailsForSeller() {
        assertThrows(IllegalAccessError.class,
                () -> service.customerCheckout(seller, List.of()));
    }

    @Test
    void addToCartProductNotFound() {
        when(repo.getProducts()).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> service.addToCart(customer, "X"));
    }

    @Test
    void sellerAddProductInvalidPrice() {
        assertThrows(IllegalArgumentException.class, () -> service.sellerAddProduct(seller, "P", -1));
    }

    @Test
    void viewOrdersAccessDenied() {
        assertThrows(IllegalAccessError.class, () -> service.customerViewMyOrders(seller));
    }

    @Test
    void checkoutEmptyCartFails() {
        assertThrows(IllegalArgumentException.class, () -> service.customerCheckout(customer, List.of()));
    }

    @Test
    void calculateTotalNullCart() {
        assertEquals(0, service.calculateCartTotal(null));
    }

    @Test
    void redirectForSeller() {
        assertEquals("/admin/orders", service.getPostLoginRedirectPath(seller));
    }

    @Test
    void sellerAddProductMinPrice() {
        service.sellerAddProduct(seller, "Cheap", 0.01);
        verify(repo).addProduct(argThat(p -> p.getPrice() == 0.01));
    }

    @Test
    void checkoutClearsUserCart() {
        when(repo.getProducts()).thenReturn(List.of(new Product("P", 10)));
        service.addToCart(customer, "P");
        service.customerCheckout(customer, service.getCart(customer));
        assertTrue(service.getCart(customer).isEmpty());
    }

    @Test
    void sellerConfirmCallsRepo() {
        service.sellerConfirmOrder(seller, 5);
        verify(repo).updateOrderStatus(5, "Confirmed");
    }

    @Test
    void clearCartSuccess() {
        when(repo.getProducts()).thenReturn(List.of(new Product("P", 10)));
        service.addToCart(customer, "P");
        assertEquals(1, service.getCart(customer).size());
        service.clearCart(customer);
        assertTrue(service.getCart(customer).isEmpty());
    }

    @Test
    void customerViewMyOrdersSuccess() {
        when(repo.getOrdersByCustomer("c"))
                .thenReturn(List.of(new com.github.arsenmonets.models.Order(1, "c", List.of(), "Pending")));
        assertEquals(1, service.customerViewMyOrders(customer).size());
    }

    @Test
    void sellerViewAllOrdersSuccess() {
        when(repo.getOrders())
                .thenReturn(List.of(new com.github.arsenmonets.models.Order(1, "c", List.of(), "Pending")));
        assertEquals(1, service.sellerViewAllOrders(seller).size());
    }

    @Test
    void sellerUpdateProductSuccess() {
        Product p = new Product("Apple", 10);
        service.sellerUpdateProduct(seller, p);
        verify(repo).updateProduct(p);
    }

    @Test
    void sellerDeleteProductSuccess() {
        service.sellerDeleteProduct(seller, 1);
        verify(repo).deleteProduct(1);
    }

    @Test
    void sellerManageInventorySuccess() {
        List<Product> products = List.of(new Product("A", 10), new Product("B", 20));
        service.sellerManageInventory(seller, products);
        verify(repo, times(2)).updateProduct(any(Product.class));
    }

    @Test
    void addToCartNullUser() {
        assertThrows(IllegalAccessError.class, () -> service.addToCart(null, "P"));
    }

    @Test
    void getCartNullUser() {
        assertThrows(IllegalAccessError.class, () -> service.getCart(null));
    }

    @Test
    void clearCartNullUser() {
        assertThrows(IllegalAccessError.class, () -> service.clearCart(null));
    }

    @Test
    void calculateCartTotalEmpty() {
        assertEquals(0, service.calculateCartTotal(List.of()));
    }

    @Test
    void sellerAddProductEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> service.sellerAddProduct(seller, "", 10));
    }

    @Test
    void sellerAddProductNullName() {
        assertThrows(IllegalArgumentException.class, () -> service.sellerAddProduct(seller, null, 10));
    }
}