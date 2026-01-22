/** Clasa pentru BookingRepository
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO events (host_user_id, location_id, sport_id, referee_id, start_time, end_time, status) " +
                   "VALUES (:hostId, :locationId, :sportId, :refereeId, :startTime, :endTime, :status)", nativeQuery = true)
    void insertEventNative(@Param("hostId") Long hostId,
                           @Param("locationId") Long locationId,
                           @Param("sportId") Long sportId,
                           @Param("refereeId") Long refereeId,
                           @Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime,
                           @Param("status") String status);

    @Query(value = "SELECT LAST_INSERT_ID()", nativeQuery = true)
    Long getLastInsertedId();

    // PostgreSQL - obtine ultimul ID inserat pentru events
    @Query(value = "SELECT currval(pg_get_serial_sequence('events', 'event_id'))", nativeQuery = true)
    Long getLastInsertedEventId();

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO bookings (event_id, payer_user_id, total_amount, payment_status, created_at) " +
                   "VALUES (:eventId, :payerId, :totalAmount, :paymentStatus, :createdAt)", nativeQuery = true)
    void insertBookingNative(@Param("eventId") Long eventId,
                             @Param("payerId") Long payerId,
                             @Param("totalAmount") BigDecimal totalAmount,
                             @Param("paymentStatus") String paymentStatus,
                             @Param("createdAt") LocalDateTime createdAt);

    // ============ DELETE QUERIES (SQL NATIVE) ============

    // Sterge toate booking-urile unui utilizator (payer)
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM bookings WHERE payer_user_id = :userId", nativeQuery = true)
    void deleteByPayerUserIdNative(@Param("userId") Long userId);

    // Sterge booking-urile pentru un anumit eveniment
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM bookings WHERE event_id = :eventId", nativeQuery = true)
    void deleteByEventIdNative(@Param("eventId") Long eventId);
}