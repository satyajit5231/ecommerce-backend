package com.satyajeet.ecommerce;
import com.satyajeet.ecommerce.dto.*;
import com.satyajeet.ecommerce.entity.Product;
import com.satyajeet.ecommerce.exception.ResourceNotFoundException;
import com.satyajeet.ecommerce.repository.ProductRepository;
import com.satyajeet.ecommerce.service.ProductService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository productRepository;
    @InjectMocks ProductService productService;

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProduct() {
        ProductRequest req = new ProductRequest();
        req.setName("MacBook Pro"); req.setCategory("Electronics");
        req.setPrice(BigDecimal.valueOf(1299.99)); req.setStock(50);
        Product saved = Product.builder().id(1L).name("MacBook Pro")
            .category("Electronics").price(BigDecimal.valueOf(1299.99)).stock(50).build();
        when(productRepository.save(any())).thenReturn(saved);
        ProductResponse res = productService.createProduct(req);
        assertNotNull(res);
        assertEquals("MacBook Pro", res.getName());
        verify(productRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw when product not found")
    void shouldThrowWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);
        productService.deleteProduct(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }
}
