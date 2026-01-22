
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    // Top 5 locații după numărul total de ore rezervate într-o anumită lună și an
    @Query(value = "SELECT l.*, SUM(EXTRACT(EPOCH FROM (e.end_time - e.start_time))/3600) AS total_hours " +
                   "FROM locations l " +
                   "JOIN events e ON l.location_id = e.location_id " +
                   "WHERE EXTRACT(YEAR FROM e.start_time) = :year " +
                   "AND EXTRACT(MONTH FROM e.start_time) = :month " +
                   "GROUP BY l.location_id " +
                   "ORDER BY total_hours DESC " +
                   "LIMIT 5", nativeQuery = true)
    List<Object[]> findTop5LocationsByHoursForMonth(@Param("year") int year, @Param("month") int month);

    // Interogare cu subquery (NOT EXISTS) și parametru variabil:
    // Returnează locațiile care NU au niciun eveniment într-o anumită lună și an
    @Query(value = "SELECT * FROM locations l WHERE NOT EXISTS (" +
                   "SELECT 1 FROM events e WHERE e.location_id = l.location_id " +
                   "AND EXTRACT(YEAR FROM e.start_time) = :year " +
                   "AND EXTRACT(MONTH FROM e.start_time) = :month)", nativeQuery = true)
    List<Location> findLocationsWithoutEventsInMonth(@Param("year") int year, @Param("month") int month);


    // JOIN Query 1: Locations cu sports (LEFT JOIN)
    @Query(value = "SELECT DISTINCT l.* FROM locations l " +
                   "LEFT JOIN location_sports ls ON l.location_id = ls.location_id " +
                   "LEFT JOIN sports s ON ls.sport_id = s.sport_id", nativeQuery = true)
    List<Location> findAllLocationsNative();

    // JOIN Query 2: Location by ID cu sports
    @Query(value = "SELECT l.* FROM locations l " +
                   "LEFT JOIN location_sports ls ON l.location_id = ls.location_id " +
                   "WHERE l.location_id = :id", nativeQuery = true)
    Optional<Location> findByIdNative(@Param("id") Long id);

    // JOIN Query 3: Locations cu un anumit sport
    @Query(value = "SELECT l.* FROM locations l " +
                   "INNER JOIN location_sports ls ON l.location_id = ls.location_id " +
                   "INNER JOIN sports s ON ls.sport_id = s.sport_id " +
                   "WHERE s.sport_id = :sportId", nativeQuery = true)
    List<Location> findBySportIdNative(@Param("sportId") Long sportId);

    // Query cu parametru variabil - cautare dupa nume
    @Query(value = "SELECT * FROM locations WHERE name LIKE CONCAT('%', :name, '%')", nativeQuery = true)
    List<Location> findByNameContainingNative(@Param("name") String name);

    // Query cu filtrare dupa pret maxim
    @Query(value = "SELECT * FROM locations WHERE price_per_hour <= :maxPrice", nativeQuery = true)
    List<Location> findByMaxPriceNative(@Param("maxPrice") Double maxPrice);

    // Query cu filtrare dupa capacitate minima
    @Query(value = "SELECT * FROM locations WHERE capacity >= :minCapacity", nativeQuery = true)
    List<Location> findByMinCapacityNative(@Param("minCapacity") Integer minCapacity);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO locations (name, address, price_per_hour, capacity, latitude, longitude, image_url) " +
                   "VALUES (:name, :address, :price, :capacity, :latitude, :longitude, :imageUrl)", nativeQuery = true)
    void insertLocationNative(@Param("name") String name,
                              @Param("address") String address,
                              @Param("price") Double price,
                              @Param("capacity") Integer capacity,
                              @Param("latitude") Double latitude,
                              @Param("longitude") Double longitude,
                              @Param("imageUrl") String imageUrl);

    @Query(value = "SELECT currval(pg_get_serial_sequence('locations', 'location_id'))", nativeQuery = true)
    Long getLastInsertedId();

    // Insert pentru relatia many-to-many location_sports
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO location_sports (location_id, sport_id) VALUES (:locationId, :sportId)", nativeQuery = true)
    void insertLocationSportNative(@Param("locationId") Long locationId, @Param("sportId") Long sportId);


    @Modifying
    @Transactional
    @Query(value = "UPDATE locations SET name = :name, address = :address, price_per_hour = :price, " +
                   "capacity = :capacity, latitude = :latitude, longitude = :longitude, image_url = :imageUrl " +
                   "WHERE location_id = :id", nativeQuery = true)
    void updateLocationNative(@Param("id") Long id,
                              @Param("name") String name,
                              @Param("address") String address,
                              @Param("price") Double price,
                              @Param("capacity") Integer capacity,
                              @Param("latitude") Double latitude,
                              @Param("longitude") Double longitude,
                              @Param("imageUrl") String imageUrl);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM location_sports WHERE location_id = :locationId", nativeQuery = true)
    void deleteLocationSportsNative(@Param("locationId") Long locationId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM locations WHERE location_id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);


    // Query cu AVG - pret mediu pe locatie
    @Query(value = "SELECT AVG(price_per_hour) FROM locations", nativeQuery = true)
    Double getAveragePrice();

    // Query cu SUM si GROUP BY - capacitate totala pe oras (din adresa)
    @Query(value = "SELECT address, SUM(capacity) as total_capacity FROM locations GROUP BY address", nativeQuery = true)
    List<Object[]> getTotalCapacityByAddress();

    // Query cu COUNT si HAVING - adrese cu mai mult de N locatii
    @Query(value = "SELECT address, COUNT(*) as location_count FROM locations " +
                   "GROUP BY address HAVING COUNT(*) >= :minCount", nativeQuery = true)
    List<Object[]> findAddressesWithMinLocations(@Param("minCount") int minCount);

    // Query cu subquery - locatii cu pret peste medie
    @Query(value = "SELECT * FROM locations WHERE price_per_hour > " +
                   "(SELECT AVG(price_per_hour) FROM locations)", nativeQuery = true)
    List<Location> findLocationsAboveAveragePrice();

    // Verificare existenta
    @Query(value = "SELECT COUNT(*) > 0 FROM locations WHERE location_id = :id", nativeQuery = true)

    boolean existsByIdNative(@Param("id") Long id);
}
