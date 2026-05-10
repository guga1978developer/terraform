package com.br.springbootexemples.terraform.service;

import com.br.springbootexemples.terraform.dto.ProductRequest;
import com.br.springbootexemples.terraform.dto.ProductResponse;
import com.br.springbootexemples.terraform.entity.Product;
import com.br.springbootexemples.terraform.exception.ResourceNotFoundException;
import com.br.springbootexemples.terraform.mapper.ProductMapper;
import com.br.springbootexemples.terraform.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    private Product product;
    private ProductRequest productRequest;
    private ProductResponse productResponse;
    private UUID productId;

    @BeforeEach
    void setup() {
        productId = UUID.randomUUID();

        product = Product.builder()
                .id(productId)
                .name("Notebook")
                .description("Notebook de alta performance")
                .price(new BigDecimal("3500.00"))
                .stock(10)
                .category("Eletrônicos")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        productRequest = ProductRequest.builder()
                .name("Notebook")
                .description("Notebook de alta performance")
                .price(new BigDecimal("3500.00"))
                .stock(10)
                .category("Eletrônicos")
                .build();

        productResponse = ProductResponse.builder()
                .id(productId)
                .name("Notebook")
                .description("Notebook de alta performance")
                .price(new BigDecimal("3500.00"))
                .stock(10)
                .category("Eletrônicos")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void testFindById_Success() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        ProductResponse response = productService.findById(productId);

        assertNotNull(response);
        assertEquals(product.getName(), response.getName());
        assertEquals(product.getPrice(), response.getPrice());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    @DisplayName("Deve lançar exceção quando produto não encontrado")
    void testFindById_NotFound() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.findById(productId));
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    @DisplayName("Deve listar todos os produtos com paginação")
    void testFindAll_Success() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product), pageable, 1);
        when(productRepository.findAll(pageable)).thenReturn(productPage);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        Page<ProductResponse> response = productService.findAll(pageable);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        verify(productRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Deve criar produto com sucesso")
    void testCreate_Success() {
        when(productMapper.toEntity(productRequest)).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        ProductResponse response = productService.create(productRequest);

        assertNotNull(response);
        assertEquals(product.getName(), response.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve atualizar produto com sucesso")
    void testUpdate_Success() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        ProductResponse response = productService.update(productId, productRequest);

        assertNotNull(response);
        assertEquals(product.getName(), response.getName());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve deletar produto com sucesso")
    void testDelete_Success() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        productService.delete(productId);

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    @DisplayName("Deve listar todas as categorias")
    void testFindAllCategories_Success() {
        List<String> categories = Arrays.asList("Eletrônicos", "Livros", "Roupas");
        when(productRepository.findAllCategories()).thenReturn(categories);

        List<String> response = productService.findAllCategories();

        assertNotNull(response);
        assertEquals(3, response.size());
        verify(productRepository, times(1)).findAllCategories();
    }
}

