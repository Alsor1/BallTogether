/** Clasa pentru EventRepository
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // ============ SELECT QUERIES WITH JOINS (SQL NATIVE) ============

    // Query simplu - toate evenimentele
    @Query(value = "SELECT * FROM events", nativeQuery = true)
    List<Event> findAllNative();

    // Query cu parametru variabil - by ID
    @Query(value = "SELECT * FROM events WHERE event_id = :id", nativeQuery = true)
    Optional<Event> findByIdNative(@Param("id") Long id);

    // JOIN Query 1: Evenimente cu host (INNER JOIN cu users)
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN users u ON e.host_user_id = u.user_id " +
                   "WHERE e.host_user_id = :hostId", nativeQuery = true)
    List<Event> findByHostIdNative(@Param("hostId") Long hostId);

    // JOIN Query 2: Evenimente cu host dupa email
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN users u ON e.host_user_id = u.user_id " +
                   "WHERE u.email = :email", nativeQuery = true)
    List<Event> findByHostEmailNative(@Param("email") String email);

    // JOIN Query 3: Evenimente cu locatie
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "WHERE e.location_id = :locationId", nativeQuery = true)
    List<Event> findByLocationIdNative(@Param("locationId") Long locationId);

    // JOIN Query 4: Evenimente viitoare la o locatie
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "WHERE e.location_id = :locationId AND e.end_time > :now", nativeQuery = true)
    List<Event> findFutureEventsByLocationNative(@Param("locationId") Long locationId, 
                                                  @Param("now") LocalDateTime now);

    // JOIN Query 5: Evenimente cu arbitru (INNER JOIN cu referees si users)
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN referees r ON e.referee_id = r.referee_id " +
                   "INNER JOIN users u ON r.user_id = u.user_id " +
                   "WHERE r.user_id = :userId", nativeQuery = true)
    List<Event> findByRefereeUserIdNative(@Param("userId") Long userId);

    // JOIN Query 6: Evenimente cu sport
    @Query(value = "SELECT e.* FROM events e " +
                   "INNER JOIN sports s ON e.sport_id = s.sport_id " +
                   "WHERE e.sport_id = :sportId", nativeQuery = true)
    List<Event> findBySportIdNative(@Param("sportId") Long sportId);

    // Query cu multiple JOINs - toate relatiile
    @Query(value = "SELECT e.*, u.full_name as host_name, l.name as location_name, s.name as sport_name " +
                   "FROM events e " +
                   "INNER JOIN users u ON e.host_user_id = u.user_id " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "INNER JOIN sports s ON e.sport_id = s.sport_id " +
                   "LEFT JOIN referees r ON e.referee_id = r.referee_id", nativeQuery = true)
    List<Object[]> findAllEventsWithDetailsNative();

    // ============ INSERT QUERIES (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO events (host_user_id, location_id, sport_id, start_time, end_time, status) " +
                   "VALUES (:hostId, :locationId, :sportId, :startTime, :endTime, :status)", 
           nativeQuery = true)
    void insertEventNative(@Param("hostId") Long hostId,
                           @Param("locationId") Long locationId,
                           @Param("sportId") Long sportId,
                           @Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime,
                           @Param("status") String status);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO events (host_user_id, location_id, sport_id, referee_id, start_time, end_time, status) " +
                   "VALUES (:hostId, :locationId, :sportId, :refereeId, :startTime, :endTime, :status)", 
           nativeQuery = true)
    void insertEventWithRefereeNative(@Param("hostId") Long hostId,
                                      @Param("locationId") Long locationId,
                                      @Param("sportId") Long sportId,
                                      @Param("refereeId") Long refereeId,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime,
                                      @Param("status") String status);

    @Query(value = "SELECT currval(pg_get_serial_sequence('events', 'event_id'))", nativeQuery = true)
    Long getLastInsertedId();

    // Insert participant in event (many-to-many)
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO event_participants (event_id, user_id) VALUES (:eventId, :userId)", nativeQuery = true)
    void insertParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);

    // ============ UPDATE QUERIES (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "UPDATE events SET status = :status WHERE event_id = :id", nativeQuery = true)
    void updateStatusNative(@Param("id") Long id, @Param("status") String status);

    @Modifying
    @Transactional
    @Query(value = "UPDATE events SET referee_id = :refereeId WHERE event_id = :id", nativeQuery = true)
    void updateRefereeNative(@Param("id") Long id, @Param("refereeId") Long refereeId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE events SET referee_id = NULL WHERE event_id = :id", nativeQuery = true)
    void removeRefereeNative(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE events SET start_time = :startTime, end_time = :endTime WHERE event_id = :id", nativeQuery = true)
    void updateEventTimeNative(@Param("id") Long id, 
                               @Param("startTime") LocalDateTime startTime, 
                               @Param("endTime") LocalDateTime endTime);

    // ============ DELETE QUERIES (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM event_participants WHERE event_id = :eventId", nativeQuery = true)
    void deleteEventParticipantsNative(@Param("eventId") Long eventId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM event_participants WHERE event_id = :eventId AND user_id = :userId", nativeQuery = true)
    void deleteParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);

    // Sterge toate participarile unui utilizator din toate evenimentele
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM event_participants WHERE user_id = :userId", nativeQuery = true)
    void deleteAllParticipationsByUserIdNative(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM events WHERE event_id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM events WHERE host_user_id = :hostId", nativeQuery = true)
    void deleteByHostIdNative(@Param("hostId") Long hostId);

    // ============ COMPLEX QUERIES (SQL NATIVE) ============

    // Query 1 cu GROUP BY - numara evenimente pe locatie
    @Query(value = "SELECT l.name, COUNT(e.event_id) as event_count FROM events e " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "GROUP BY e.location_id, l.name", nativeQuery = true)
    List<Object[]> countEventsByLocation();

    // Query 2 cu GROUP BY si HAVING - locatii cu minim N evenimente
    @Query(value = "SELECT l.name, COUNT(e.event_id) as event_count FROM events e " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "GROUP BY e.location_id, l.name " +
                   "HAVING COUNT(e.event_id) >= :minEvents", nativeQuery = true)
    List<Object[]> findLocationsWithMinEvents(@Param("minEvents") int minEvents);

    // Query 3 cu COUNT si GROUP BY - evenimente pe status
    @Query(value = "SELECT status, COUNT(*) as count FROM events GROUP BY status", nativeQuery = true)
    List<Object[]> countEventsByStatus();

    // Query 4 cu AVG - durata medie a evenimentelor (in ore)
    @Query(value = "SELECT AVG(TIMESTAMPDIFF(HOUR, start_time, end_time)) FROM events", nativeQuery = true)
    Double getAverageEventDuration();

    // Query 5 cu SUM si GROUP BY - ore totale rezervate pe locatie
    @Query(value = "SELECT l.name, SUM(TIMESTAMPDIFF(HOUR, e.start_time, e.end_time)) as total_hours " +
                   "FROM events e " +
                   "INNER JOIN locations l ON e.location_id = l.location_id " +
                   "GROUP BY e.location_id, l.name", nativeQuery = true)
    List<Object[]> getTotalHoursByLocation();

    // Query 6 cu SUBQUERY - evenimente la locatii populare (peste medie)
    @Query(value = "SELECT e.* FROM events e WHERE e.location_id IN " +
                   "(SELECT location_id FROM events GROUP BY location_id " +
                   "HAVING COUNT(*) > (SELECT AVG(cnt) FROM (SELECT COUNT(*) as cnt FROM events GROUP BY location_id) as subq))", 
           nativeQuery = true)
    List<Event> findEventsAtPopularLocations();

    // Query 7 cu SUBQUERY - utilizatori care au gazduit cel putin N evenimente
    @Query(value = "SELECT u.* FROM users u WHERE u.user_id IN " +
                   "(SELECT host_user_id FROM events GROUP BY host_user_id HAVING COUNT(*) >= :minEvents)", 
           nativeQuery = true)
    List<Object[]> findActiveHosts(@Param("minEvents") int minEvents);

    // Query cu COUNT pentru participanti la un eveniment
    @Query(value = "SELECT COUNT(*) FROM event_participants WHERE event_id = :eventId", nativeQuery = true)
    int countParticipantsNative(@Param("eventId") Long eventId);

    // Query cu MAX - ultimul eveniment
    @Query(value = "SELECT * FROM events WHERE start_time = (SELECT MAX(start_time) FROM events)", nativeQuery = true)
    Optional<Event> findLatestEvent();

    // ============ VALIDATION QUERIES (SQL NATIVE) ============

    // Verifica suprapunere evenimente pentru locatie
    @Query(value = "SELECT COUNT(*) > 0 FROM events " +
                   "WHERE location_id = :locationId " +
                   "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
    boolean existsOverlappingEventNative(@Param("locationId") Long locationId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    // Verifica suprapunere evenimente pentru arbitru
    @Query(value = "SELECT COUNT(*) > 0 FROM events " +
                   "WHERE referee_id = :refereeId " +
                   "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
    boolean existsOverlappingEventForRefereeNative(@Param("refereeId") Long refereeId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);

    // Gaseste arbitrii ocupati intr-un interval
    @Query(value = "SELECT DISTINCT referee_id FROM events " +
                   "WHERE referee_id IS NOT NULL " +
                   "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
    List<Long> findBusyRefereeIdsNative(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);

    // Verifica existenta eveniment
    @Query(value = "SELECT COUNT(*) > 0 FROM events WHERE event_id = :id", nativeQuery = true)
    boolean existsByIdNative(@Param("id") Long id);

    // ============ METODE JPQL PENTRU COMPATIBILITATE ============

    @Query("SELECT e FROM Event e WHERE e.host.id = :hostId")
    List<Event> findByHostId(@Param("hostId") Long hostId);

    @Query("SELECT e FROM Event e WHERE e.host.email = :email")
    List<Event> findByHostEmail(@Param("email") String email);

    @Query("SELECT DISTINCT e FROM Event e " +
           "LEFT JOIN FETCH e.participants p " +
           "LEFT JOIN FETCH e.referee r " +
           "WHERE e.host.id = :userId " +
           "OR :userId IN (SELECT p.id FROM e.participants p) " +
           "OR (e.referee IS NOT NULL AND e.referee.user.id = :userId)")
    List<Event> findAllRelatedToUser(@Param("userId") Long userId);

    @Query("SELECT e FROM Event e WHERE e.referee.user.id = :userId")
    List<Event> findByRefereeUserId(@Param("userId") Long userId);

    @Query("SELECT e FROM Event e WHERE e.location.id = :locationId")
    List<Event> findByLocationId(@Param("locationId") Long locationId);

    @Query("SELECT e FROM Event e WHERE e.location.id = :locationId AND e.endTime > :now")
    List<Event> findFutureEventsByLocation(@Param("locationId") Long locationId, @Param("now") LocalDateTime now);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Event e " +
           "WHERE e.location.id = :locationId " +
           "AND ((:startTime < e.endTime) AND (:endTime > e.startTime))")
    boolean existsOverlappingEvent(@Param("locationId") Long locationId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Event e " +
           "WHERE e.referee.id = :refereeId " +
           "AND ((:startTime < e.endTime) AND (:endTime > e.startTime))")
    boolean existsOverlappingEventForReferee(@Param("refereeId") Long refereeId,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    @Query("SELECT DISTINCT e.referee.id FROM Event e " +
           "WHERE e.referee IS NOT NULL " +
           "AND ((:startTime < e.endTime) AND (:endTime > e.startTime))")
    List<Long> findBusyRefereeIds(@Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);
}