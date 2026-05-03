package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.client.UserClient;
import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// Need to access OrderRepository
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CartRepository cartRepository;
    private final ProductClient productClient;
    private final UserClient userClient;

    @Autowired
    private org.springframework.context.ApplicationContext context;

    private JpaRepository<Order, Long> getOrderRepo() {
        return (JpaRepository<Order, Long>) context.getBean("orderRepository");
    }

    // ══════════════════════════════════════════════
    //  PLACE ORDER (from Cart)
    // ══════════════════════════════════════════════

    @Transactional
    public OrderDTO.OrderResponse placeOrder(OrderDTO.PlaceOrderRequest request) {
        log.info("═══ PLACING ORDER for User ID: {} ═══", request.getUserId());

        // 1. Get user's cart
        Cart cart = cartRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Cart is empty. Add items before placing order."));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty. Add items before placing order.");
        }

        // 2. Fetch user details from User Service via Feign
        UserClient.UserResponse user = userClient.getUserById(request.getUserId());
        log.info("  → Fetched user: {} {}", user.firstName(), user.lastName());

        // 3. Validate stock & reduce for each item via Product Service Feign
        for (CartItem cartItem : cart.getItems()) {
            log.info("  → Reducing stock: {} x{}", cartItem.getProductName(), cartItem.getQuantity());
            productClient.reduceStock(cartItem.getProductId(), cartItem.getQuantity());
        }

        // 4. Generate unique order number
        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 5. Determine shipping address (from request override or user profile)
        String shipAddr = request.getShippingAddress() != null ? request.getShippingAddress() : user.addressLine();
        String shipCity = request.getShippingCity() != null ? request.getShippingCity() : user.city();
        String shipState = request.getShippingState() != null ? request.getShippingState() : user.state();
        String shipZip = request.getShippingZipCode() != null ? request.getShippingZipCode() : user.zipCode();
        String shipCountry = request.getShippingCountry() != null ? request.getShippingCountry() : user.country();

        // 6. Calculate total amount
        BigDecimal totalAmount = cart.getItems().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 7. Create order entity
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(request.getUserId())
                .shippingName(user.firstName() + " " + user.lastName())
                .shippingAddress(shipAddr)
                .shippingCity(shipCity)
                .shippingState(shipState)
                .shippingZipCode(shipZip)
                .shippingCountry(shipCountry)
                .totalAmount(totalAmount)
                .status(Order.OrderStatus.CONFIRMED)
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "COD")
                .build();

        // 8. Convert cart items → order items
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .productId(cartItem.getProductId())
                    .productName(cartItem.getProductName())
                    .unitPrice(cartItem.getUnitPrice())
                    .quantity(cartItem.getQuantity())
                    .totalPrice(cartItem.getTotalPrice())
                    .build();
            order.addItem(orderItem);
        }

        // 9. Save order
        Order savedOrder = getOrderRepo().save(order);
        log.info("  → Order placed: {} | Total: ${}", orderNumber, totalAmount);

        // 10. Clear user's cart after successful order
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("  → Cart cleared for user {}", request.getUserId());
        log.info("═══ ORDER {} COMPLETED ═══", orderNumber);

        return mapToOrderResponse(savedOrder, user);
    }

    // ══════════════════════════════════════════════
    //  VIEW ORDER BY ID
    // ══════════════════════════════════════════════

    public OrderDTO.OrderResponse getOrderById(Long orderId) {
        Order order = getOrderRepo().findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        // Fetch user info
        UserClient.UserResponse user;
        try {
            user = userClient.getUserById(order.getUserId());
        } catch (Exception e) {
            user = null; // Graceful degradation
        }

        return mapToOrderResponse(order, user);
    }

    // ══════════════════════════════════════════════
    //  VIEW ORDER BY ORDER NUMBER
    // ══════════════════════════════════════════════

    public OrderDTO.OrderResponse getOrderByNumber(String orderNumber) {
        // Use native query approach
        List<Order> orders = getOrderRepo().findAll().stream()
                .filter(o -> o.getOrderNumber().equals(orderNumber))
                .collect(Collectors.toList());
        
        if (orders.isEmpty()) {
            throw new RuntimeException("Order not found: " + orderNumber);
        }

        Order order = orders.get(0);
        UserClient.UserResponse user;
        try {
            user = userClient.getUserById(order.getUserId());
        } catch (Exception e) {
            user = null;
        }

        return mapToOrderResponse(order, user);
    }

    // ══════════════════════════════════════════════
    //  VIEW ALL ORDERS BY USER
    // ══════════════════════════════════════════════

    public List<OrderDTO.OrderSummary> getOrdersByUserId(Long userId) {
        return getOrderRepo().findAll().stream()
                .filter(o -> o.getUserId().equals(userId))
                .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════
    //  GET ALL ORDERS (admin)
    // ══════════════════════════════════════════════

    public List<OrderDTO.OrderSummary> getAllOrders() {
        return getOrderRepo().findAll().stream()
                .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════
    //  UPDATE ORDER STATUS
    // ══════════════════════════════════════════════

    @Transactional
    public OrderDTO.OrderResponse updateOrderStatus(Long orderId, String status) {
        Order order = getOrderRepo().findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
        Order updated = getOrderRepo().save(order);

        return mapToOrderResponse(updated, null);
    }

    // ─── Mappers ───

    private OrderDTO.OrderResponse mapToOrderResponse(Order order, UserClient.UserResponse user) {
        var items = order.getItems().stream()
                .map(i -> OrderDTO.OrderItemResponse.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .unitPrice(i.getUnitPrice())
                        .quantity(i.getQuantity())
                        .totalPrice(i.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.OrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .customerName(user != null ? user.firstName() + " " + user.lastName() : order.getShippingName())
                .customerEmail(user != null ? user.email() : "N/A")
                .shippingInfo(OrderDTO.ShippingInfo.builder()
                        .name(order.getShippingName())
                        .address(order.getShippingAddress())
                        .city(order.getShippingCity())
                        .state(order.getShippingState())
                        .zipCode(order.getShippingZipCode())
                        .country(order.getShippingCountry())
                        .build())
                .items(items)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .paymentMethod(order.getPaymentMethod())
                .orderDate(order.getOrderDate())
                .build();
    }

    private OrderDTO.OrderSummary mapToSummary(Order order) {
        return OrderDTO.OrderSummary.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .totalItems(order.getItems().size())
                .orderDate(order.getOrderDate())
                .build();
    }
}
