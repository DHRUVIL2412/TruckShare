package com.truckshare.repository;

import com.truckshare.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByRouteId(Long routeId);

    @Query("SELECT b FROM Booking b JOIN Route r ON b.routeId = r.id JOIN Truck t ON r.truckId = t.id WHERE t.transporterId = :transporterId")
    List<Booking> findIncomingBookings(@Param("transporterId") Long transporterId);
}
