/** Clasa pentru RefereeRepository
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Referee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefereeRepository extends JpaRepository<Referee, Long> {

    // ============ SELECT QUERIES WITH JOINS (SQL NATIVE) ============

    // JOIN Query: Referee cu User
    @Query(value = "SELECT r.* FROM referees r " +
                   "INNER JOIN users u ON r.user_id = u.user_id " +
                   "WHERE r.user_id = :userId", nativeQuery = true)
    Optional<Referee> findByUserIdNative(@Param("userId") Long userId);

    // JOIN Query: Toti arbitrii cu datele utilizatorului
    @Query(value = "SELECT r.* FROM referees r " +
                   "INNER JOIN users u ON r.user_id = u.user_id", nativeQuery = true)
    List<Referee> findAllWithUserNative();

    // JOIN Query: Arbitrii cu un anumit sport
    @Query(value = "SELECT DISTINCT r.* FROM referees r " +
                   "INNER JOIN referee_sports rs ON r.referee_id = rs.referee_id " +
                   "INNER JOIN sports s ON rs.sport_id = s.sport_id " +
                   "WHERE s.sport_id = :sportId", nativeQuery = true)
    List<Referee> findBySportIdNative(@Param("sportId") Long sportId);

    // Query cu parametru variabil - find by ID
    @Query(value = "SELECT * FROM referees WHERE referee_id = :id", nativeQuery = true)
    Optional<Referee> findByIdNative(@Param("id") Long id);

    // Query cu filtru dupa tarif maxim
    @Query(value = "SELECT * FROM referees WHERE rate_per_hour <= :maxRate", nativeQuery = true)
    List<Referee> findByMaxRateNative(@Param("maxRate") BigDecimal maxRate);

    // ============ INSERT QUERY (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO referees (user_id, bio, rate_per_hour, image_url) " +
                   "VALUES (:userId, :bio, :ratePerHour, :imageUrl)", nativeQuery = true)
    void insertRefereeNative(@Param("userId") Long userId,
                             @Param("bio") String bio,
                             @Param("ratePerHour") BigDecimal ratePerHour,
                             @Param("imageUrl") String imageUrl);

    @Query(value = "SELECT currval(pg_get_serial_sequence('referees', 'referee_id'))", nativeQuery = true)
    Long getLastInsertedId();

    // Insert pentru relatia many-to-many referee_sports
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO referee_sports (referee_id, sport_id) VALUES (:refereeId, :sportId)", nativeQuery = true)
    void insertRefereeSportNative(@Param("refereeId") Long refereeId, @Param("sportId") Long sportId);

    // ============ UPDATE QUERY (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "UPDATE referees SET bio = :bio, rate_per_hour = :ratePerHour, image_url = :imageUrl " +
                   "WHERE referee_id = :id", nativeQuery = true)
    void updateRefereeNative(@Param("id") Long id,
                             @Param("bio") String bio,
                             @Param("ratePerHour") BigDecimal ratePerHour,
                             @Param("imageUrl") String imageUrl);

    // ============ DELETE QUERIES (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM referee_sports WHERE referee_id = :refereeId", nativeQuery = true)
    void deleteRefereeSportsNative(@Param("refereeId") Long refereeId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM referees WHERE referee_id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM referees WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserIdNative(@Param("userId") Long userId);

    // ============ COMPLEX QUERIES ============

    // Query cu AVG - tarif mediu al arbitrilor
    @Query(value = "SELECT AVG(rate_per_hour) FROM referees", nativeQuery = true)
    BigDecimal getAverageRate();

    // Query cu COUNT - numara arbitrii
    @Query(value = "SELECT COUNT(*) FROM referees", nativeQuery = true)
    Long countRefereesNative();

    // Query cu subquery - arbitrii cu tarif peste medie
    @Query(value = "SELECT * FROM referees WHERE rate_per_hour > " +
                   "(SELECT AVG(rate_per_hour) FROM referees)", nativeQuery = true)
    List<Referee> findRefereesAboveAverageRate();

    // JOIN Query cu GROUP BY si HAVING - sporturi cu minim N arbitrii
    @Query(value = "SELECT s.name, COUNT(rs.referee_id) as referee_count FROM sports s " +
                   "INNER JOIN referee_sports rs ON s.sport_id = rs.sport_id " +
                   "GROUP BY s.sport_id, s.name " +
                   "HAVING COUNT(rs.referee_id) >= :minCount", nativeQuery = true)
    List<Object[]> findSportsWithMinReferees(@Param("minCount") int minCount);

    // Metoda JPQL pentru compatibilitate
    @Query("SELECT r FROM Referee r WHERE r.user.id = :userId")
    Optional<Referee> findByUserId(@Param("userId") Long userId);
}