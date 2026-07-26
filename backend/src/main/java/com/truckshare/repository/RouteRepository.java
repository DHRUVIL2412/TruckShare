package com.truckshare.repository;

import com.truckshare.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    
    @Query("SELECT DISTINCT r FROM Route r LEFT JOIN r.stops s WHERE LOWER(r.source) = LOWER(:source) AND (LOWER(r.destination) = LOWER(:destination) OR LOWER(s.location) = LOWER(:destination)) AND r.availableCapacityKg >= :capacity")
    List<Route> searchRoutes(@Param("source") String source, @Param("destination") String destination, @Param("capacity") Double capacity);

    @Query("SELECT r FROM Route r JOIN Truck t ON r.truckId = t.id WHERE t.transporterId = :transporterId")
    List<Route> findByTransporterId(@Param("transporterId") Long transporterId);
}
