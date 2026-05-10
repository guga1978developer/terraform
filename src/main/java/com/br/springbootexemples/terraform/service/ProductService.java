package com.br.springbootexemples.terraform.service;

import com.br.springbootexemples.terraform.dto.ProductRequest;
import com.br.springbootexemples.terraform.dto.ProductResponse;
import com.br.springbootexemples.terraform.entity.Product;
import com.br.springbootexemples.terraform.exception.ResourceNotFoundException;
import com.br.springbootexemples.terraform.mapper.ProductMapper;
import com.br.springbootexemples.terraform.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;

    /**
     * Buscar produto por ID com cache
     * TTL: 10 minutos
     */
    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public ProductResponse findById(UUID id) {
        log.info("Buscando produto com ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com ID: " + id));
        return productMapper.toResponse(product);
    }

    /**
     * Listar todos os produtos com paginação e cache
     * TTL: 5 minutos por página
     */
    @Cacheable(value = "products_page", key = "#pageable.pageNumber + ':' + #pageable.pageSize", unless = "#result == null")
    public Page<ProductResponse> findAll(Pageable pageable) {
        log.info("Listando produtos com paginação: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(productMapper::toResponse);
    }

    /**
     * Listar produtos por categoria com paginação
     */
    public Page<ProductResponse> findByCategory(String category, Pageable pageable) {
        log.info("Listando produtos da categoria: {}", category);
        Page<Product> products = productRepository.findByCategory(category, pageable);
        return products.map(productMapper::toResponse);
    }

    /**
     * Buscar produtos por nome
     */
    public Page<ProductResponse> findByName(String name, Pageable pageable) {
        log.info("Buscando produtos por nome: {}", name);
        Page<Product> products = productRepository.findByNameContainingIgnoreCase(name, pageable);
        return products.map(productMapper::toResponse);
    }

    /**
     * Listar todas as categorias com cache
     * TTL: 30 minutos
     */
    @Cacheable(value = "categories", unless = "#result == null || #result.isEmpty()")
    public List<String> findAllCategories() {
        log.info("Buscando todas as categorias");
        return productRepository.findAllCategories();
    }

    /**
     * Criar novo produto
     * Invalida caches de listagem
     */
    @CacheEvict(value = {"products_page", "categories"}, allEntries = true)
    public ProductResponse create(ProductRequest request) {
        log.info("Criando novo produto: {}", request.getName());
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        log.info("Produto criado com sucesso. ID: {}", savedProduct.getId());
        return productMapper.toResponse(savedProduct);
    }

    /**
     * Atualizar produto existente
     * Invalida caches do produto específico e listagem
     */
    @CacheEvict(value = {"products", "products_page", "categories"}, allEntries = true)
    public ProductResponse update(UUID id, ProductRequest request) {
        log.info("Atualizando produto com ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com ID: " + id));

        productMapper.updateEntityFromRequest(request, product);
        Product updatedProduct = productRepository.save(product);
        log.info("Produto atualizado com sucesso. ID: {}", updatedProduct.getId());
        return productMapper.toResponse(updatedProduct);
    }

    /**
     * Deletar produto
     * Invalida todos os caches
     */
    @CacheEvict(value = {"products", "products_page", "categories"}, allEntries = true)
    public void delete(UUID id) {
        log.info("Deletando produto com ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com ID: " + id));
        productRepository.delete(product);
        log.info("Produto deletado com sucesso. ID: {}", id);
    }

    /**
     * Buscar produtos com paginação e filtros
     */
    public Page<ProductResponse> filter(String name, String category, Pageable pageable) {
        log.info("Filtrando produtos. Name: {}, Category: {}", name, category);

        if (name != null && !name.isEmpty()) {
            return findByName(name, pageable);
        }

        if (category != null && !category.isEmpty()) {
            return findByCategory(category, pageable);
        }

        return findAll(pageable);
    }
}

