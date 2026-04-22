package airportparking.app.service;

import airportparking.app.database.entity.Product;
import airportparking.app.database.entity.UnitPrice;
import airportparking.app.database.repository.ProductRepository;
import airportparking.app.database.repository.OrderLineRepository;
import airportparking.app.dto.CreateProductRequest;
import airportparking.app.dto.ProductPage;
import airportparking.app.dto.ProductResponse;
import airportparking.app.dto.UpdateProductRequest;
import airportparking.app.dto.UnitPriceTierInput;
import airportparking.app.exception.ProductNotFoundException;
import airportparking.app.mapper.ProductMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderLineRepository orderLineRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          OrderLineRepository orderLineRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.orderLineRepository = orderLineRepository;
        this.productMapper = productMapper;
    }

    public ProductPage findAll(Pageable pageable) {
        Page<Product> page = productRepository.findAll(pageable);
        List<ProductResponse> content = page.getContent().stream()
                .map(productMapper::toResponse)
                .toList();
        return new ProductPage()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }

    public ProductResponse findById(UUID id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Product product = productMapper.toEntity(request);
        request.getUnitPrices().forEach(input -> {
            UnitPrice up = productMapper.toUnitPrice(input);
            up.setProduct(product);
            product.getUnitPrices().add(up);
        });
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(UUID id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getAvailableFrom() != null) product.setAvailableFrom(request.getAvailableFrom());
        product.setAvailableTo(request.getAvailableTo());
        if (request.getUnitPrices() != null) {
            mergeUnitPrices(product, request.getUnitPrices());
        }
        return productMapper.toResponse(product);
    }

    private void mergeUnitPrices(Product product, List<UnitPriceTierInput> inputs) {
        Map<BigDecimal, UnitPrice> existingByAmount = product.getUnitPrices().stream()
                .collect(Collectors.toMap(UnitPrice::getAmount, up -> up));
        Map<BigDecimal, UnitPriceTierInput> incomingByAmount = inputs.stream()
                .collect(Collectors.toMap(UnitPriceTierInput::getAmount, i -> i));

        // Update matched tiers in place; add new ones
        incomingByAmount.forEach((amount, input) -> {
            UnitPrice existing = existingByAmount.get(amount);
            if (existing != null) {
                existing.setPrice(input.getPrice());
            } else {
                UnitPrice up = productMapper.toUnitPrice(input);
                up.setProduct(product);
                product.getUnitPrices().add(up);
            }
        });

        // Remove tiers that are no longer in the incoming list, only if not referenced by any order
        existingByAmount.forEach((amount, up) -> {
            if (!incomingByAmount.containsKey(amount)
                    && !orderLineRepository.existsByUnitPrice_Id(up.getId())) {
                product.getUnitPrices().remove(up);
            }
        });
    }

    @Transactional
    public void delete(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productRepository.delete(product);
    }
}
