package com.satyajeet.ecommerce.service;
import com.satyajeet.ecommerce.dto.*;
import com.satyajeet.ecommerce.entity.Product;
import com.satyajeet.ecommerce.exception.ResourceNotFoundException;
import com.satyajeet.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public Page<ProductResponse> getAllProducts(int page, int size, String category, String sortBy) {
        Sort sort = Sort.by(sortBy != null ? sortBy : "createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = (category != null && !category.isEmpty())
            ? productRepository.findByCategory(category, pageable)
            : productRepository.findAll(pageable);
        return products.map(this::toResponse);
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = Product.builder()
            .name(request.getName()).description(request.getDescription())
            .category(request.getCategory()).price(request.getPrice())
            .stock(request.getStock()).build();
        return toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        return toResponse(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id))
            throw new ResourceNotFoundException("Product not found: " + id);
        productRepository.deleteById(id);
    }

    public ProductResponse getProductById(Long id) {
        return toResponse(productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id)));
    }

    private ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
            .id(p.getId()).name(p.getName()).description(p.getDescription())
            .category(p.getCategory()).price(p.getPrice()).stock(p.getStock())
            .createdAt(p.getCreatedAt()).build();
    }
}
