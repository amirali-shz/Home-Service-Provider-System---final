package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findByOrderIdOrderByOfferedPriceAsc(Long orderId);

    List<Offer> findByOrderIdOrderByOfferedPriceDesc(Long orderId);

    List<Offer> findByOrderIdOrderByExpertSumPointsAsc(Long orderId);

    List<Offer> findByOrderIdOrderByExpertSumPointsDesc(Long orderId);

    Page<Offer> findByExpertId (Long expertId, Pageable pageable);

}
