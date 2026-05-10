package com.br.springbootexemples.terraform.controller;

import com.br.springbootexemples.terraform.dto.ProductRequest;
import com.br.springbootexemples.terraform.dto.ProductResponse;
import com.br.springbootexemples.terraform.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductResponse productResponse;
    private ProductRequest productRequest;
    private UUID productId;

    @BeforeEach
    void setup() {
        productId = UUID.randomUUID();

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

        productRequest = ProductRequest.builder()
                .name("Notebook")
                .description("Notebook de alta performance")
                .price(new BigDecimal("3500.00"))
                .stock(10)
                .category("Eletrônicos")
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/products - Deve listar todos os produtos")
    void testListAll_Success() throws Exception {
        Pageable pageable = PageRequest.of(0, 20);
        Page<ProductResponse> page = new PageImpl<>(Arrays.asList(productResponse), pageable, 1);
        when(productService.filter(eq(null), eq(null), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        verify(productService, times(1)).filter(eq(null), eq(null), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Deve buscar produto por ID")
    void testFindById_Success() throws Exception {
        when(productService.findById(productId)).thenReturn(productResponse);

        mockMvc.perform(get("/api/v1/products/" + productId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.name").value("Notebook"));

        verify(productService, times(1)).findById(productId);
    }

    @Test
    @DisplayName("GET /api/v1/products/categories/all - Deve listar todas as categorias")
    void testFindAllCategories_Success() throws Exception {
        when(productService.findAllCategories()).thenReturn(Arrays.asList("Eletrônicos", "Livros"));

        mockMvc.perform(get("/api/v1/products/categories/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(productService, times(1)).findAllCategories();
    }

    @Test
    @DisplayName("POST /api/v1/products - Deve criar novo produto")
    void testCreate_Success() throws Exception {
        when(productService.create(any(ProductRequest.class))).thenReturn(productResponse);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Notebook"));

        verify(productService, times(1)).create(any(ProductRequest.class));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Deve atualizar produto")
    void testUpdate_Success() throws Exception {
        when(productService.update(eq(productId), any(ProductRequest.class))).thenReturn(productResponse);

        mockMvc.perform(put("/api/v1/products/" + productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Notebook"));

        verify(productService, times(1)).update(eq(productId), any(ProductRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - Deve deletar produto")
    void testDelete_Success() throws Exception {
        mockMvc.perform(delete("/api/v1/products/" + productId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).delete(productId);
    }

    @Test
    @DisplayName("POST /api/v1/products - Deve retornar erro de validação")
    void testCreate_ValidationError() throws Exception {
        ProductRequest invalidRequest = ProductRequest.builder()
                .name("")  // Nome vazio
                .price(new BigDecimal("3500.00"))
                .stock(10)
                .build();

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}

