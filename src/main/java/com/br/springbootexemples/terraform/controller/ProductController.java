package com.br.springbootexemples.terraform.controller;

import com.br.springbootexemples.terraform.dto.ProductRequest;
import com.br.springbootexemples.terraform.dto.ProductResponse;
import com.br.springbootexemples.terraform.service.ProductService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@Slf4j
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * GET /api/v1/products
     * Listar todos os produtos com paginação e filtros opcionais
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> listAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @PageableDefault(size = 20, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Listando produtos. Name: {}, Category: {}", name, category);
        Page<ProductResponse> products = productService.filter(name, category, pageable);
        return ResponseEntity.ok(products);
    }

    /**
     * GET /api/v1/products/{id}
     * Buscar produto por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable UUID id) {
        log.info("Buscando produto com ID: {}", id);
        ProductResponse product = productService.findById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * GET /api/v1/products/categories
     * Listar todas as categorias
     */
    @GetMapping("/categories/all")
    public ResponseEntity<List<String>> findAllCategories() {
        log.info("Buscando todas as categorias");
        List<String> categories = productService.findAllCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * GET /api/v1/products/category/{category}
     * Listar produtos por categoria
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<ProductResponse>> findByCategory(
            @PathVariable String category,
            @PageableDefault(size = 20, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Listando produtos da categoria: {}", category);
        Page<ProductResponse> products = productService.findByCategory(category, pageable);
        return ResponseEntity.ok(products);
    }

    /**
     * POST /api/v1/products
     * Criar novo produto
     */
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        log.info("Criando novo produto: {}", request.getName());
        ProductResponse product = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    /**
     * PUT /api/v1/products/{id}
     * Atualizar produto existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request) {
        log.info("Atualizando produto com ID: {}", id);
        ProductResponse product = productService.update(id, request);
        return ResponseEntity.ok(product);
    }

    /**
     * DELETE /api/v1/products/{id}
     * Deletar produto
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Deletando produto com ID: {}", id);
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

