package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OfferService;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSecondResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/offer")
public class OfferController {

    private final OfferService offerService;

    @PreAuthorize("hasRole('EXPERT')")
    @PostMapping("/create")
    public ResponseEntity<OfferResponseDTO> createOffer(@RequestParam Long orderId,
                                                        @AuthenticationPrincipal Person expert,
                                                        @RequestBody OfferCreationDTO dto) {
        OfferResponseDTO offer = offerService.createOffer(dto, orderId, expert.getId());
        return ResponseEntity.ok(offer);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/order-offers/{orderId}")
    public ResponseEntity<Page<OfferResponseDTO>> getOrderOffers(@PathVariable Long orderId, Pageable pageable) {
        return ResponseEntity.ok(offerService.getOrderOffersDTO(orderId, pageable));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/asc-offer-price/{orderId}/sort/price-asc")
    public ResponseEntity<Page<OfferResponseDTO>> getOrderOffersByPriceAsc(@PathVariable Long orderId, Pageable pageable) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByPriceSortAsc(orderId, pageable));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/desc-offer-price/{orderId}/sort/price-desc")
    public ResponseEntity<Page<OfferResponseDTO>> getOrderOffersByPriceDesc(@PathVariable Long orderId, Pageable pageable) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByPriceSortDesc(orderId, pageable));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/asc-offer-point/{orderId}/sort/point-asc")
    public ResponseEntity<Page<OfferResponseDTO>> getOrderOffersByExpertPointsAsc(@PathVariable Long orderId, Pageable pageable) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByExpertPointsSortAsc(orderId, pageable));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/desc-offer-point/{orderId}/sort/point-desc")
    public ResponseEntity<Page<OfferResponseDTO>> getOrderOffersByExpertPointsDesc(@PathVariable Long orderId, Pageable pageable) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByExpertPointsSortDesc(orderId, pageable));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/choose")
    public ResponseEntity<String> chooseOffer(@RequestParam Long orderId,
                                              @RequestParam Long offerId) {
        offerService.chooseExpertOffer(orderId, offerId);
        return ResponseEntity.ok("Offer chosen successfully.");
    }

    @PreAuthorize("hasRole('EXPERT')")
    @GetMapping("/offered-orders")
    public ResponseEntity<Page<OrderSecondResponseDTO>> showOfferedOrders(@AuthenticationPrincipal Person expert, Pageable pageable) {
        return ResponseEntity.ok(offerService.showOfferedOrdersList(expert.getId(), pageable));
    }

}
