package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OfferService;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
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
    public ResponseEntity<List<OfferResponseDTO>> getOrderOffers(@PathVariable Long orderId) {
        return ResponseEntity.ok(offerService.getOrderOffersDTO(orderId));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/asc-offer-price/{orderId}/sort/price-asc")
    public ResponseEntity<List<OfferResponseDTO>> getOrderOffersByPriceAsc(@PathVariable Long orderId) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByPriceSortAsc(orderId));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/desc-offer-price/{orderId}/sort/price-desc")
    public ResponseEntity<List<OfferResponseDTO>> getOrderOffersByPriceDesc(@PathVariable Long orderId) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByPriceSortDesc(orderId));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/asc-offer-point/{orderId}/sort/point-asc")
    public ResponseEntity<List<OfferResponseDTO>> getOrderOffersByExpertPointsAsc(@PathVariable Long orderId) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByExpertPointsSortAsc(orderId));
    }
    @PreAuthorize("hasRole('CUSTOMER')")

    @GetMapping("/desc-offer-point/{orderId}/sort/point-desc")
    public ResponseEntity<List<OfferResponseDTO>> getOrderOffersByExpertPointsDesc(@PathVariable Long orderId) {
        return ResponseEntity.ok(offerService.getSpecialOrderOffersByExpertPointsSortDesc(orderId));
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
    public ResponseEntity<List<OrderResponseDTO>> showOfferedOrders(@AuthenticationPrincipal Person expert,
                                                                    @RequestParam Long offerId) {
        return ResponseEntity.ok(offerService.showOfferedOrdersList(expert.getId(), offerId));
    }

}
