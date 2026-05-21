package com.example.bai04.service;

import com.example.bai04.dto.ProductRequest;
import com.example.bai04.entity.Product;
import com.example.bai04.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product create(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        return productRepository.save(product);
    }

    public Optional<Product> updateFull(Long id, ProductRequest request) {
        return productRepository.findById(id).map(product -> {
            product.setName(request.getName());
            product.setPrice(request.getPrice());
            return productRepository.save(product);
        });
    }

    public Optional<Product> updatePartial(Long id, Map<String, Object> updates) {
        return productRepository.findById(id).map(product -> {
            if (updates.containsKey("name")) {
                Object nameValue = updates.get("name");
                if (nameValue == null || String.valueOf(nameValue).trim().isEmpty()) {
                    throw new IllegalArgumentException("Tên không được để trống");
                }
                product.setName(String.valueOf(nameValue).trim());
            }

            if (updates.containsKey("price")) {
                Object priceValue = updates.get("price");
                product.setPrice(parsePrice(priceValue));
            }

            return productRepository.save(product);
        });
    }

    public boolean deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private BigDecimal parsePrice(Object priceValue) {
        if (priceValue == null) {
            throw new IllegalArgumentException("Giá không được để trống");
        }
        try {
            BigDecimal price = new BigDecimal(String.valueOf(priceValue));
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Giá phải lớn hơn hoặc bằng 0");
            }
            return price;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Giá phải là số", ex);
        }
    }
}
