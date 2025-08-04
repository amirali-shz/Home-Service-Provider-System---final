package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.AccountStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.ActivityStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OfferStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OfferService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSecondResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.FinancialException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OfferRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional
public class OfferServiceImp
        implements OfferService {

    private final OfferRepository repository;
    private final OrderService orderService;
    private final ExpertService expertService;
    private final ValidatorUtil validatorUtil;
    private final Mapper mapper;

    @Transactional
    @Override
    public OfferResponseDTO createOffer(OfferCreationDTO offerCreationDTO, Long orderId, Long expertId) {
        Order foundOrder = orderService.findOrderById(orderId);
        Expert foundExpert = expertService.findExpertById(expertId);

        checkOfferedPrice(offerCreationDTO, foundOrder);
        checkExpertStatus(foundExpert);

        validatorUtil.validate(offerCreationDTO);

        Offer offer = mapper.createOfferDtoToEntity(offerCreationDTO);

        offer.setExpert(foundExpert);
        offer.setOrder(foundOrder);

        foundOrder.getOffers().add(offer);
        foundOrder.setStatus(OrderStatus.PENDING_FOR_EXPERT_SELECTING);

        Offer savedOffer = repository.save(offer);
        orderService.save(foundOrder);

        return mapper.toOfferResponseDTO(savedOffer);
    }

    private static void checkOfferedPrice(OfferCreationDTO offerCreationDTO, Order foundOrder) {
        if (offerCreationDTO.offeredPrice() < foundOrder.getSubService().getBasePrice()) {
            throw new FinancialException("The offered price must be greater than sub-service base price!");
        }
    }

    private static void checkExpertStatus(Expert foundExpert) {
        if (foundExpert.getActivityStatus().equals(ActivityStatus.ACTIVE)
                || foundExpert.getActivityStatus().equals(ActivityStatus.WAITING)
                || foundExpert.getAccountStatus().equals(AccountStatus.NEW)
                || foundExpert.getAccountStatus().equals(AccountStatus.WAITING_TO_APPROVE)) {
            throw new AccessDeniedException("You are not allowed to perform this action yet!");
        }
    }


    @Override
    public Optional<Offer> findOfferByIdInOrder(Long offerId, List<Offer> orderOffers) {
        return orderOffers.stream()
                .filter(offer -> offer.getId().equals(offerId))
                .findFirst();
    }

    @Override
    public Offer findOfferById(Long offerId) {
        return repository.findById(offerId).orElseThrow(() -> new NotFoundException("offer not found!"));
    }

    @Override
    public Offer getAcceptedOffer(Order found) {
        Optional<Offer> foundOffer = found.getOffers().stream()
                .filter(offer -> offer.getOfferedStatus().equals(OfferStatus.ACCEPTED))
                .findFirst();
        return foundOffer.orElseThrow(() -> new NotFoundException("offer not found!"));
    }

    @Override
    public Page<OfferResponseDTO> getSpecialOrderOffersByPriceSortAsc(Long orderId, Pageable pageable) {
        List<Offer> offers = repository.findByOrderIdOrderByOfferedPriceAsc(orderId);
        List<OfferResponseDTO> dtoList = mapper.toDTOList(offers);
        return new PageImpl<>(dtoList);
    }


    @Override
    public Page<OfferResponseDTO> getSpecialOrderOffersByPriceSortDesc(Long orderId, Pageable pageable) {
        List<Offer> offers = repository.findByOrderIdOrderByOfferedPriceDesc(orderId);
        List<OfferResponseDTO> dtoList = mapper.toDTOList(offers);
        return new PageImpl<>(dtoList);
    }

    @Override
    public Page<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortAsc(Long orderId, Pageable pageable) {
        List<OfferResponseDTO> dtoList = mapper.toDTOList(repository.findByOrderIdOrderByExpertSumPointsAsc(orderId));
        return new PageImpl<>(dtoList);
    }

    @Override
    public Page<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortDesc(Long orderId, Pageable pageable) {
        List<OfferResponseDTO> dtoList = mapper.toDTOList(repository.findByOrderIdOrderByExpertSumPointsDesc(orderId));
        return new PageImpl<>(dtoList);
    }

    @Override
    public Page<Offer> getOrderOffers(Long orderId, Pageable pageable) {
        Order found = orderService.findOrderById(orderId);
        List<Offer> offerList = new ArrayList<>(found.getOffers());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), offerList.size());

        List<Offer> pageContent = (start <= end) ? offerList.subList(start, end) : Collections.emptyList();

        return new PageImpl<>(pageContent, pageable, offerList.size());
    }


    @Transactional(readOnly = true)
    @Override
    public Page<OfferResponseDTO> getOrderOffersDTO(Long orderId, Pageable pageable) {
        Order found = orderService.findOrderById(orderId);
        List<Offer> offerList = new ArrayList<>(found.getOffers());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), offerList.size());

        List<Offer> pageContent = (start <= end) ? offerList.subList(start, end) : Collections.emptyList();

        List<OfferResponseDTO> dtoPageContent = pageContent.stream()
                .map(mapper::toOfferResponseDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(dtoPageContent, pageable, offerList.size());
    }

    @Transactional
    @Override
    public void chooseExpertOffer(Long orderId, Long offerId) {
        List<Offer> orderOffers = getOrderOffersPrivate(orderId);
        if (!orderOffers.isEmpty()) {
            orderOffers.forEach(offer -> offer.setOfferedStatus(OfferStatus.REJECTED));
            Offer foundOffer = findOfferByIdInOrder(offerId, orderOffers)
                    .orElseThrow(() -> new NotFoundException("offer not found!"));
            foundOffer.setOfferedStatus(OfferStatus.ACCEPTED);
            Order foundOrder = orderService.findOrderById(orderId);
            foundOrder.setSelectedOffer(foundOffer);
            foundOrder.setStatus(OrderStatus.PENDING_FOR_COMING_EXPERT);
            orderService.save(foundOrder);
        }
    }

    private List<Offer> getOrderOffersPrivate(Long orderId) {
        Order found = orderService.findOrderById(orderId);
        Set<Offer> offers = found.getOffers();
        return new ArrayList<>(offers);
    }

    @Transactional
    @Override
    public Page<OrderSecondResponseDTO> showOfferedOrdersList(Long expertId, Pageable pageable) {
        Expert foundExpert = expertService.findExpertById(expertId);
        checkExpertAccountStatus(foundExpert);

        Page<Offer> offers = repository.findByExpertId(expertId, pageable);
        Page<Offer> acceptedOffers = getAcceptedOffers(offers);
        Page<Offer> limitedViewOffers = getLimitedViewOffers(offers);

        return buildOrderDTOs(acceptedOffers, limitedViewOffers);
    }

    private Page<OrderSecondResponseDTO> buildOrderDTOs(Page<Offer> acceptedOffers, Page<Offer> limitedViewOffers) {
        List<OrderSecondResponseDTO> list = Stream.concat(
                acceptedOffers.stream()
                        .map(offer -> mapper.fullOrderToDTO(offer.getOrder())),
                limitedViewOffers.stream()
                        .map(offer -> mapper.limitedOrderToDTO(offer.getOrder()))
        ).toList();

        Pageable pageable = acceptedOffers.getPageable();
        long total = acceptedOffers.getTotalElements() + limitedViewOffers.getTotalElements();

        return new PageImpl<>(list, pageable, total);
    }

    private Page<Offer> getAcceptedOffers(Page<Offer> offers) {
        List<Offer> filtered = offers.stream()
                .filter(offer -> OfferStatus.ACCEPTED.equals(offer.getOfferedStatus()))
                .toList();

        return new PageImpl<>(filtered, offers.getPageable(), filtered.size());
    }

    private Page<Offer> getLimitedViewOffers(Page<Offer> offers) {
        List<Offer> filtered = offers.stream()
                .filter(offer -> offer.getOfferedStatus().equals(OfferStatus.REJECTED)
                        || offer.getOfferedStatus().equals(OfferStatus.PENDING))
                .toList();
        return new PageImpl<>(filtered, offers.getPageable(), filtered.size());
    }

    private void checkExpertAccountStatus(Expert foundExpert) {
        if (foundExpert.getAccountStatus().equals(AccountStatus.WAITING_TO_APPROVE)) {
            throw new AccessDeniedException("By now you do not have access to this part!");
        }
    }
    //todo dto mapper

    @Override
    public void checkDelay(Long orderId, LocalDateTime realEndTime) {
        Order found = orderService.findOrderById(orderId);
        Offer offer = getAcceptedOffer(found);
        int delayedPoints = 0;
        if (realEndTime.isAfter(offer.getOfferedEndTime())) {
            delayedPoints = Duration.between(realEndTime, offer.getOfferedEndTime()).toHoursPart();
        }
        expertService.decreasePoint(offer, delayedPoints);
        expertService.save(offer.getExpert());
    }
}
