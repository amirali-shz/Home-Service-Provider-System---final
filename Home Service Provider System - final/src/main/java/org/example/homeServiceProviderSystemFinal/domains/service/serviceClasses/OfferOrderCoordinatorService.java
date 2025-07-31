package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OfferService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OfferOrderCoordinatorService {

    private final OfferService offerService;
    private final OrderService orderService;

    @Transactional
    public void makeOrderDone(Long orderId) {
        orderService.setOrderStatusDone(orderId);
        offerService.checkDelay(orderId, LocalDateTime.now());
    }
}

