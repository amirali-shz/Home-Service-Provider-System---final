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
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.FinancialException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OfferRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
        foundOrder.setStatus(OrderStatus.PENDING_FOR_EXPERT_ACCEPTANCE);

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
    public List<OfferResponseDTO> getSpecialOrderOffersByPriceSortAsc(Long orderId) {
        return mapper.toDTOList(repository.findByOrderIdOrderByOfferedPriceAsc(orderId));
    }

    @Override
    public List<OfferResponseDTO> getSpecialOrderOffersByPriceSortDesc(Long orderId) {
        return mapper.toDTOList(repository.findByOrderIdOrderByOfferedPriceDesc(orderId));
    }

    @Override
    public List<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortAsc(Long orderId) {
        return mapper.toDTOList(repository.findByOrderIdOrderByExpertSumPointsAsc(orderId));
    }

    @Override
    public List<OfferResponseDTO> getSpecialOrderOffersByExpertPointsSortDesc(Long orderId) {
        return mapper.toDTOList(repository.findByOrderIdOrderByExpertSumPointsDesc(orderId));
    }

    @Override
    public List<Offer> getOrderOffers(Long orderId) {
        Order found = orderService.findOrderById(orderId);
        Set<Offer> offers = found.getOffers();
        return new ArrayList<>(offers);
    }

    @Transactional(readOnly = true)
    @Override
    public List<OfferResponseDTO> getOrderOffersDTO(Long orderId) {
        Order found = orderService.findOrderById(orderId);
        Set<Offer> offers = found.getOffers();
        return mapper.toDTOList(new ArrayList<>(offers));
    }

    @Transactional
    @Override
    public void chooseExpertOffer(Long orderId, Long offerId) {
        List<Offer> orderOffers = getOrderOffers(orderId);
        if (!orderOffers.isEmpty()) {
            orderOffers.forEach(offer -> offer.setOfferedStatus(OfferStatus.REJECTED));
            Offer foundOffer = findOfferByIdInOrder(offerId, orderOffers)
                    .orElseThrow(() -> new NotFoundException("offer not found!"));
            foundOffer.setOfferedStatus(OfferStatus.ACCEPTED);
            Order foundOrder = orderService.findOrderById(orderId);
            foundOrder.setSelectedOffer(foundOffer);
            foundOrder.setStatus(OrderStatus.PENDING_FOR_EXPERT_ACCEPTANCE);
            orderService.save(foundOrder);
        }
    }

    @Transactional
    @Override
    public List<OrderResponseDTO> showOfferedOrdersList(Long expertId, Long OfferId) {
        Expert foundExpert = expertService.findExpertById(expertId);

        if (foundExpert.getAccountStatus().equals(AccountStatus.WAITING_TO_APPROVE)
                || foundExpert.getActivityStatus().equals(ActivityStatus.ACTIVE)) {
            throw new AccessDeniedException("By now you do not have access to this part!");
        }

        List<Offer> offers = repository.findByExpertId(expertId);

        List<Object> acceptedOffers = offers.stream()
                .mapMulti((offer, condition) -> {
                    if (offer.getOfferedStatus().equals(OfferStatus.ACCEPTED)) {
                        condition.accept(offer);
                    }
                })
                .toList();

        List<Object> otherOffers = offers.stream()
                .mapMulti((offer, condition) -> {
                    if (offer.getOfferedStatus().equals(OfferStatus.REJECTED)
                            || offer.getOfferedStatus().equals(OfferStatus.PENDING)) {
                        condition.accept(offer);
                    }
                })
                .toList();

        List<Order> orders = new ArrayList<>();
        offers.forEach(offer -> orders.add(offer.getOrder()));
        return mapper.orderToDTOList(orders);
    } //todo یه سری اوردر ها اکسپت شدن، اون اوردرها تمام اطلاعاتش برای متخصص مربوطه باید قابل تمایش باشد. اگر افری اکسپت نشده، میتونه یه سری اطلاعات رو ببینه نه همشون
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
