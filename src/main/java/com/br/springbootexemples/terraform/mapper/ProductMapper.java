package com.br.springbootexemples.terraform.mapper;

import com.br.springbootexemples.terraform.dto.ProductRequest;
import com.br.springbootexemples.terraform.dto.ProductResponse;
import com.br.springbootexemples.terraform.entity.Product;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    @Autowired
    private ModelMapper modelMapper;

    public Product toEntity(ProductRequest request) {
        return modelMapper.map(request, Product.class);
    }

    public ProductResponse toResponse(Product product) {
        return modelMapper.map(product, ProductResponse.class);
    }

    public List<ProductResponse> toResponseList(List<Product> products) {
        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void updateEntityFromRequest(ProductRequest request, Product product) {
        modelMapper.map(request, product);
    }
}

