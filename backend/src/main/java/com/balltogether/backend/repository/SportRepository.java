/** Clasa pentru SportRepository
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SportRepository extends JpaRepository<Sport, Long> {

    // ============ SELECT QUERIES (SQL NATIVE) ============

    @Query(value = "SELECT * FROM sports", nativeQuery = true)
    List<Sport> findAllNative();

    @Query(value = "SELECT * FROM sports WHERE sport_id = :id", nativeQuery = true)
    Optional<Sport> findByIdNative(@Param("id") Long id);

    @Query(value = "SELECT * FROM sports WHERE name = :name", nativeQuery = true)
    Optional<Sport> findByNameNative(@Param("name") String name);

    @Query(value = "SELECT * FROM sports WHERE name LIKE CONCAT('%', :search, '%')", nativeQuery = true)
    List<Sport> searchByNameNative(@Param("search") String search);

    // ============ COMPLEX QUERIES ============

    // Query cu COUNT - numara sporturile
    @Query(value = "SELECT COUNT(*) FROM sports", nativeQuery = true)
    Long countSportsNative();

    // JOIN Query - sporturi cu numar de locatii care le ofera
    @Query(value = "SELECT s.name, COUNT(ls.location_id) as location_count FROM sports s " +
                   "LEFT JOIN location_sports ls ON s.sport_id = ls.sport_id " +
                   "GROUP BY s.sport_id, s.name", nativeQuery = true)
    List<Object[]> countLocationsPerSport();

    // JOIN Query cu HAVING - sporturi disponibile in minim N locatii
    @Query(value = "SELECT s.name, COUNT(ls.location_id) as location_count FROM sports s " +
                   "LEFT JOIN location_sports ls ON s.sport_id = ls.sport_id " +
                   "GROUP BY s.sport_id, s.name " +
                   "HAVING COUNT(ls.location_id) >= :minLocations", nativeQuery = true)
    List<Object[]> findSportsWithMinLocations(@Param("minLocations") int minLocations);
}
