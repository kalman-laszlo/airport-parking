package airportparking.app.controller;

import airportparking.app.api.ProductsApi;
import airportparking.app.dto.CreateProductRequest;
import airportparking.app.dto.ProductPage;
import airportparking.app.dto.ProductResponse;
import airportparking.app.dto.UpdateProductRequest;
import airportparking.app.service.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ProductController implements ProductsApi {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public ResponseEntity<ProductPage> listProducts(Integer page, Integer size) {
        return ResponseEntity.ok(productService.findAll(PageRequest.of(page, size)));
    }

    @Override
    public ResponseEntity<ProductResponse> getProduct(UUID id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @Override
    public ResponseEntity<ProductResponse> createProduct(CreateProductRequest request) {
        return ResponseEntity.status(201).body(productService.create(request));
    }

    @Override
    public ResponseEntity<ProductResponse> updateProduct(UUID id, UpdateProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @Override
    public ResponseEntity<Void> deleteProduct(UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
