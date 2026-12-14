package com.erkutozer.services;


import com.erkutozer.dto.PageResponseDto;
import com.erkutozer.dto.ProductResponseDto;
import com.erkutozer.entity.Product;
import com.erkutozer.exception.RecordNotFoundException;
import com.erkutozer.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public PageResponseDto<ProductResponseDto> getAllProducts(Pageable pageable){
        Page<Product> page = productRepository.findAll(pageable);
        return PageResponseDto.from(page.map(ProductResponseDto::from));
    }

    public ProductResponseDto getProductById(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Böyle bir ürün bulunmamaktadır: " + id));
        return ProductResponseDto.from(product);
    }
}
