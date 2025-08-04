package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSecondResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OfferService {

    OfferResponseDTO createOffer (OfferCreationDTO offerCreationDTO, Long orderId, Long expertid);

    Optional<Offer> findOfferByIdInOrder(Long offerId, List<Offer> orderOffers);

    Offer findOfferById(Long offerId);

    Offer getAcceptedOffer(Order found);

   Page<OfferResponseDTO> getSpecialOrderOffersByPriceSortAsc(Long orderId, Pageable pageable);

   Page<OfferResponseDTO> getSpecialOrderOffersByPriceSortDesc(Long orderId, Pageable pageable);

   Page<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortAsc(Long orderId, Pageable pageable);

   Page<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortDesc(Long orderId, Pageable pageable);

    Page<Offer> getOrderOffers(Long orderId, Pageable pageable);

    @Transactional(readOnly = true)
    Page<OfferResponseDTO> getOrderOffersDTO(Long orderId, Pageable pageable);

    @Transactional
    void chooseExpertOffer(Long orderId, Long offerId);

    @Transactional
    Page<OrderSecondResponseDTO> showOfferedOrdersList(Long expertId, Pageable pageable);

    void checkDelay(Long orderId, LocalDateTime realEndTime);
}
