package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSecondResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OfferService {

    OfferResponseDTO createOffer (OfferCreationDTO offerCreationDTO, Long orderId, Long expertid);

    Optional<Offer> findOfferByIdInOrder(Long offerId, List<Offer> orderOffers);

    Offer findOfferById(Long offerId);

    Offer getAcceptedOffer(Order found);

    List<OfferResponseDTO> getSpecialOrderOffersByPriceSortAsc(Long orderId);

    List<OfferResponseDTO> getSpecialOrderOffersByPriceSortDesc(Long orderId);

    List<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortAsc(Long orderId);

    List<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortDesc(Long orderId);

    List<Offer> getOrderOffers(Long orderId);

    @Transactional(readOnly = true)
    List<OfferResponseDTO> getOrderOffersDTO(Long orderId);

    @Transactional
    void chooseExpertOffer(Long orderId, Long offerId);

    @Transactional
    List<OrderSecondResponseDTO> showOfferedOrdersList(Long expertId);

    void checkDelay(Long orderId, LocalDateTime realEndTime);
}
