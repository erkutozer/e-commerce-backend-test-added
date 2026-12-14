package com.erkutozer.services;

import com.erkutozer.dto.*;
import com.erkutozer.entity.Order;
import com.erkutozer.entity.OrderItem;
import com.erkutozer.entity.Product;
import com.erkutozer.entity.User;
import com.erkutozer.exception.InsufficientStockException;
import com.erkutozer.exception.RecordNotFoundException;
import com.erkutozer.repository.OrderRepository;
import com.erkutozer.repository.ProductRepository;
import com.erkutozer.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponseDto createOrder(CreateOrderRequestDto request, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundException("Bu kullanıcı bulunamadı: " + userId));

        Map<Long, Integer> quantities = new LinkedHashMap<>();

        for (OrderItemRequestDto orderItem : request.items()) {
            quantities.merge(orderItem.productId(), orderItem.quantity(), Integer::sum);
        }

        Map<Long, Product> products = productRepository.findAllById(quantities.keySet())
                .stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        List<Long> missing = quantities.keySet()
                .stream().filter(id -> !products.containsKey(id)).toList();

        if (!missing.isEmpty()) {
            throw new RecordNotFoundException("Böyle bir ürün yok: " + missing);
        }

        Order order = new Order();
        order.setFullName(request.fullName().trim());
        order.setAddress(request.address().trim());
        order.setCity(request.city().trim());
        order.setEmail(request.email().trim());
        order.setUser(user);
        order.setPhone(request.phone().trim());
        order.setOrderNumber("SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));

        BigDecimal total = BigDecimal.ZERO;


        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Product product = products.get(entry.getKey());
            int quantity = entry.getValue();

            if (productRepository.decreaseStock(product.getId(), quantity) == 0) {
                throw new InsufficientStockException("Yetersiz stok: " + product.getTitle());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductTitle(product.getTitle());
            orderItem.setThumbnail(product.getThumbnail());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(product.getPrice());

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            order.addItem(orderItem);

        }
        order.setTotalAmount(total);
        return OrderResponseDto.from(orderRepository.save(order));

    }


    @Transactional(readOnly = true)
    public PageResponseDto<OrderSummaryResponseDto> getMyOrders(@NotNull Long userId, Pageable pageable) {
        Pageable fixed = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return PageResponseDto.from(orderRepository.findByUserId(userId, fixed)
                .map(OrderSummaryResponseDto::from));
    }


    @Transactional(readOnly = true)
    public OrderResponseDto getMyOrder(Long userId, String orderNumber) {
        Order order = orderRepository.findByUserIdAndOrderNumber(userId, orderNumber)
                .orElseThrow(() -> new RecordNotFoundException("Sipariş bulunamadı!"));
        return OrderResponseDto.from(order);
    }


}
