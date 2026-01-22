# BallTogether - SQL Queries în Spring Boot

Acest document prezintă toate interogările SQL native implementate în proiect folosind Spring Data JPA cu `@Query(nativeQuery = true)`.

---

# 1. SELECT Queries Simple

**1.1** `UserRepository.java`
```java
@Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
Optional<Users> findByEmailNative(@Param("email") String email);
```

**1.2** `UserRepository.java`
```java
@Query(value = "SELECT * FROM users", nativeQuery = true)
List<Users> findAllNative();
```

**1.3** `UserRepository.java`
```java
@Query(value = "SELECT * FROM users WHERE user_id = :id", nativeQuery = true)
Optional<Users> findByIdNative(@Param("id") Long id);
```

**1.4** `UserRepository.java`
```java
@Query(value = "SELECT * FROM users WHERE full_name LIKE CONCAT('%', :name, '%')", nativeQuery = true)
List<Users> findByNameContainingNative(@Param("name") String name);
```

**1.5** `UserRepository.java`
```java
@Query(value = "SELECT * FROM users WHERE role = :role", nativeQuery = true)
List<Users> findByRoleNative(@Param("role") String role);
```

**1.6** `EventRepository.java`
```java
@Query(value = "SELECT * FROM events", nativeQuery = true)
List<Event> findAllNative();
```

**1.7** `EventRepository.java`
```java
@Query(value = "SELECT * FROM events WHERE event_id = :id", nativeQuery = true)
Optional<Event> findByIdNative(@Param("id") Long id);
```

**1.8** `LocationRepository.java`
```java
@Query(value = "SELECT * FROM locations WHERE name LIKE CONCAT('%', :name, '%')", nativeQuery = true)
List<Location> findByNameContainingNative(@Param("name") String name);
```

**1.9** `LocationRepository.java`
```java
@Query(value = "SELECT * FROM locations WHERE price_per_hour <= :maxPrice", nativeQuery = true)
List<Location> findByMaxPriceNative(@Param("maxPrice") Double maxPrice);
```

**1.10** `LocationRepository.java`
```java
@Query(value = "SELECT * FROM locations WHERE capacity >= :minCapacity", nativeQuery = true)
List<Location> findByMinCapacityNative(@Param("minCapacity") Integer minCapacity);
```

**1.11** `RefereeRepository.java`
```java
@Query(value = "SELECT * FROM referees WHERE referee_id = :id", nativeQuery = true)
Optional<Referee> findByIdNative(@Param("id") Long id);
```

**1.12** `RefereeRepository.java`
```java
@Query(value = "SELECT * FROM referees WHERE rate_per_hour <= :maxRate", nativeQuery = true)
List<Referee> findByMaxRateNative(@Param("maxRate") BigDecimal maxRate);
```

**1.13** `SportRepository.java`
```java
@Query(value = "SELECT * FROM sports", nativeQuery = true)
List<Sport> findAllNative();
```

**1.14** `SportRepository.java`
```java
@Query(value = "SELECT * FROM sports WHERE sport_id = :id", nativeQuery = true)
Optional<Sport> findByIdNative(@Param("id") Long id);
```

**1.15** `SportRepository.java`
```java
@Query(value = "SELECT * FROM sports WHERE name = :name", nativeQuery = true)
Optional<Sport> findByNameNative(@Param("name") String name);
```

**1.16** `SportRepository.java`
```java
@Query(value = "SELECT * FROM sports WHERE name LIKE CONCAT('%', :search, '%')", nativeQuery = true)
List<Sport> searchByNameNative(@Param("search") String search);
```

---

# 2. SELECT cu JOIN

**2.1** `EventRepository.java` - INNER JOIN cu users
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN users u ON e.host_user_id = u.user_id " +
               "WHERE e.host_user_id = :hostId", nativeQuery = true)
List<Event> findByHostIdNative(@Param("hostId") Long hostId);
```

**2.2** `EventRepository.java` - INNER JOIN cu users (dupa email)
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN users u ON e.host_user_id = u.user_id " +
               "WHERE u.email = :email", nativeQuery = true)
List<Event> findByHostEmailNative(@Param("email") String email);
```

**2.3** `EventRepository.java` - INNER JOIN cu locations
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "WHERE e.location_id = :locationId", nativeQuery = true)
List<Event> findByLocationIdNative(@Param("locationId") Long locationId);
```

**2.4** `EventRepository.java` - INNER JOIN + filtru temporal
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "WHERE e.location_id = :locationId AND e.end_time > :now", nativeQuery = true)
List<Event> findFutureEventsByLocationNative(@Param("locationId") Long locationId, 
                                              @Param("now") LocalDateTime now);
```

**2.5** `EventRepository.java` - DOUBLE JOIN (referees + users)
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN referees r ON e.referee_id = r.referee_id " +
               "INNER JOIN users u ON r.user_id = u.user_id " +
               "WHERE r.user_id = :userId", nativeQuery = true)
List<Event> findByRefereeUserIdNative(@Param("userId") Long userId);
```

**2.6** `EventRepository.java` - MULTIPLE JOINs (4 tabele)
```java
@Query(value = "SELECT e.*, u.full_name as host_name, l.name as location_name, s.name as sport_name " +
               "FROM events e " +
               "INNER JOIN users u ON e.host_user_id = u.user_id " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "INNER JOIN sports s ON e.sport_id = s.sport_id " +
               "LEFT JOIN referees r ON e.referee_id = r.referee_id", nativeQuery = true)
List<Object[]> findAllEventsWithDetailsNative();
```

**2.7** `LocationRepository.java` - LEFT JOIN cu location_sports
```java
@Query(value = "SELECT DISTINCT l.* FROM locations l " +
               "LEFT JOIN location_sports ls ON l.location_id = ls.location_id " +
               "LEFT JOIN sports s ON ls.sport_id = s.sport_id", nativeQuery = true)
List<Location> findAllLocationsNative();
```

**2.8** `LocationRepository.java` - INNER JOIN pentru sport specific
```java
@Query(value = "SELECT l.* FROM locations l " +
               "INNER JOIN location_sports ls ON l.location_id = ls.location_id " +
               "INNER JOIN sports s ON ls.sport_id = s.sport_id " +
               "WHERE s.sport_id = :sportId", nativeQuery = true)
List<Location> findBySportIdNative(@Param("sportId") Long sportId);
```

**2.9** `RefereeRepository.java` - INNER JOIN cu users
```java
@Query(value = "SELECT r.* FROM referees r " +
               "INNER JOIN users u ON r.user_id = u.user_id " +
               "WHERE r.user_id = :userId", nativeQuery = true)
Optional<Referee> findByUserIdNative(@Param("userId") Long userId);
```

**2.10** `RefereeRepository.java` - INNER JOIN toti arbitrii
```java
@Query(value = "SELECT r.* FROM referees r " +
               "INNER JOIN users u ON r.user_id = u.user_id", nativeQuery = true)
List<Referee> findAllWithUserNative();
```

**2.11** `RefereeRepository.java` - DOUBLE JOIN pentru sport specific
```java
@Query(value = "SELECT DISTINCT r.* FROM referees r " +
               "INNER JOIN referee_sports rs ON r.referee_id = rs.referee_id " +
               "INNER JOIN sports s ON rs.sport_id = s.sport_id " +
               "WHERE s.sport_id = :sportId", nativeQuery = true)
List<Referee> findBySportIdNative(@Param("sportId") Long sportId);
```

---

# 3. SELECT cu GROUP BY

**3.1** `UserRepository.java` - COUNT cu GROUP BY
```java
@Query(value = "SELECT role, COUNT(*) as count FROM users GROUP BY role", nativeQuery = true)
List<Object[]> countUsersByRole();
```

**3.2** `EventRepository.java` - COUNT evenimente pe locatie
```java
@Query(value = "SELECT l.name, COUNT(e.event_id) as event_count FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name", nativeQuery = true)
List<Object[]> countEventsByLocation();
```

**3.3** `EventRepository.java` - COUNT pe status
```java
@Query(value = "SELECT status, COUNT(*) as count FROM events GROUP BY status", nativeQuery = true)
List<Object[]> countEventsByStatus();
```

**3.4** `EventRepository.java` - SUM cu GROUP BY
```java
@Query(value = "SELECT l.name, SUM(TIMESTAMPDIFF(HOUR, e.start_time, e.end_time)) as total_hours " +
               "FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name", nativeQuery = true)
List<Object[]> getTotalHoursByLocation();
```

**3.5** `SportRepository.java` - JOIN cu GROUP BY
```java
@Query(value = "SELECT s.name, COUNT(ls.location_id) as location_count FROM sports s " +
               "LEFT JOIN location_sports ls ON s.sport_id = ls.sport_id " +
               "GROUP BY s.sport_id, s.name", nativeQuery = true)
List<Object[]> countLocationsPerSport();
```

---

# 4. SELECT cu HAVING

**4.1** `UserRepository.java` - HAVING cu COUNT
```java
@Query(value = "SELECT role, COUNT(*) as count FROM users " +
               "GROUP BY role HAVING COUNT(*) >= :minCount", nativeQuery = true)
List<Object[]> findRolesWithMinUsers(@Param("minCount") int minCount);
```

**4.2** `EventRepository.java` - HAVING pe evenimente
```java
@Query(value = "SELECT l.name, COUNT(e.event_id) as event_count FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name " +
               "HAVING COUNT(e.event_id) >= :minEvents", nativeQuery = true)
List<Object[]> findLocationsWithMinEvents(@Param("minEvents") int minEvents);
```

**4.3** `SportRepository.java` - HAVING pe locatii
```java
@Query(value = "SELECT s.name, COUNT(ls.location_id) as location_count FROM sports s " +
               "LEFT JOIN location_sports ls ON s.sport_id = ls.sport_id " +
               "GROUP BY s.sport_id, s.name " +
               "HAVING COUNT(ls.location_id) >= :minLocations", nativeQuery = true)
List<Object[]> findSportsWithMinLocations(@Param("minLocations") int minLocations);
```

---

# 5. SELECT cu Funcții Agregat (COUNT, AVG, SUM, MAX)

**5.1** `RefereeRepository.java` - AVG
```java
@Query(value = "SELECT AVG(rate_per_hour) FROM referees", nativeQuery = true)
BigDecimal getAverageRate();
```

**5.2** `RefereeRepository.java` - COUNT
```java
@Query(value = "SELECT COUNT(*) FROM referees", nativeQuery = true)
Long countRefereesNative();
```

**5.3** `SportRepository.java` - COUNT
```java
@Query(value = "SELECT COUNT(*) FROM sports", nativeQuery = true)
Long countSportsNative();
```

**5.4** `EventRepository.java` - SELECT cu MAX (subquery)
```java
@Query(value = "SELECT * FROM events WHERE start_time = (SELECT MAX(start_time) FROM events)", nativeQuery = true)
Optional<Event> findLatestEvent();
```

---

# 6. SELECT cu SUBQUERY

**6.1** `EventRepository.java` - Subquery cu AVG intern
```java
@Query(value = "SELECT e.* FROM events e WHERE e.location_id IN " +
               "(SELECT location_id FROM events GROUP BY location_id " +
               "HAVING COUNT(*) > (SELECT AVG(cnt) FROM (SELECT COUNT(*) as cnt FROM events GROUP BY location_id) as subq))", 
       nativeQuery = true)
List<Event> findEventsAtPopularLocations();
```

**6.2** `EventRepository.java` - Subquery pentru utilizatori activi
```java
@Query(value = "SELECT u.* FROM users u WHERE u.user_id IN " +
               "(SELECT host_user_id FROM events GROUP BY host_user_id HAVING COUNT(*) >= :minEvents)", 
       nativeQuery = true)
List<Object[]> findActiveHosts(@Param("minEvents") int minEvents);
```

---

# 7. SELECT cu Verificare Suprapunere (Business Logic)

**7.1** `EventRepository.java` - Suprapunere pentru locatie
```java
@Query(value = "SELECT COUNT(*) > 0 FROM events " +
               "WHERE location_id = :locationId " +
               "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
boolean existsOverlappingEventNative(@Param("locationId") Long locationId,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);
```

**7.2** `EventRepository.java` - Suprapunere pentru arbitru
```java
@Query(value = "SELECT COUNT(*) > 0 FROM events " +
               "WHERE referee_id = :refereeId " +
               "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
boolean existsOverlappingEventForRefereeNative(@Param("refereeId") Long refereeId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime);
```

**7.3** `EventRepository.java` - Gasire arbitri ocupati
```java
@Query(value = "SELECT DISTINCT referee_id FROM events " +
               "WHERE referee_id IS NOT NULL " +
               "AND ((:startTime < end_time) AND (:endTime > start_time))", nativeQuery = true)
List<Long> findBusyRefereeIdsNative(@Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime);
```

---

# 8. INSERT Queries

**8.1** `UserRepository.java`
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO users (full_name, email, password_hash, role) " +
               "VALUES (:fullName, :email, :passwordHash, :role)", nativeQuery = true)
void insertUserNative(@Param("fullName") String fullName,
                      @Param("email") String email,
                      @Param("passwordHash") String passwordHash,
                      @Param("role") String role);
```

**8.2** `EventRepository.java` - INSERT eveniment fara arbitru
```java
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
```

**8.3** `EventRepository.java` - INSERT eveniment cu arbitru
```java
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
```

**8.4** `EventRepository.java` - INSERT participant (M:N)
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO event_participants (event_id, user_id) VALUES (:eventId, :userId)", nativeQuery = true)
void insertParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);
```

**8.5** `LocationRepository.java` - INSERT locatie
```java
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
```

**8.6** `LocationRepository.java` - INSERT relatie M:N
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO location_sports (location_id, sport_id) VALUES (:locationId, :sportId)", nativeQuery = true)
void insertLocationSportNative(@Param("locationId") Long locationId, @Param("sportId") Long sportId);
```

**8.7** `RefereeRepository.java` - INSERT arbitru
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO referees (user_id, bio, rate_per_hour, image_url) " +
               "VALUES (:userId, :bio, :ratePerHour, :imageUrl)", nativeQuery = true)
void insertRefereeNative(@Param("userId") Long userId,
                         @Param("bio") String bio,
                         @Param("ratePerHour") BigDecimal ratePerHour,
                         @Param("imageUrl") String imageUrl);
```

**8.8** `RefereeRepository.java` - INSERT relatie M:N
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO referee_sports (referee_id, sport_id) VALUES (:refereeId, :sportId)", nativeQuery = true)
void insertRefereeSportNative(@Param("refereeId") Long refereeId, @Param("sportId") Long sportId);
```

**8.9** `BookingRepository.java` - INSERT booking
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO bookings (event_id, payer_user_id, total_amount, payment_status, created_at) " +
               "VALUES (:eventId, :payerId, :totalAmount, :paymentStatus, :createdAt)", nativeQuery = true)
void insertBookingNative(@Param("eventId") Long eventId,
                         @Param("payerId") Long payerId,
                         @Param("totalAmount") BigDecimal totalAmount,
                         @Param("paymentStatus") String paymentStatus,
                         @Param("createdAt") LocalDateTime createdAt);
```

---

# 9. Obtinere Ultim ID Inserat (PostgreSQL)

**9.1** `EventRepository.java`
```java
@Query(value = "SELECT currval(pg_get_serial_sequence('events', 'event_id'))", nativeQuery = true)
Long getLastInsertedId();
```

**9.2** `LocationRepository.java`
```java
@Query(value = "SELECT currval(pg_get_serial_sequence('locations', 'location_id'))", nativeQuery = true)
Long getLastInsertedId();
```

**9.3** `RefereeRepository.java`
```java
@Query(value = "SELECT currval(pg_get_serial_sequence('referees', 'referee_id'))", nativeQuery = true)
Long getLastInsertedId();
```

**9.4** `BookingRepository.java`
```java
@Query(value = "SELECT currval(pg_get_serial_sequence('events', 'event_id'))", nativeQuery = true)
Long getLastInsertedEventId();
```

---

# 10. UPDATE Queries

**10.1** `UserRepository.java` - UPDATE rol
```java
@Modifying
@Transactional
@Query(value = "UPDATE users SET role = :role WHERE user_id = :id", nativeQuery = true)
void updateUserRoleNative(@Param("id") Long id, @Param("role") String role);
```

**10.2** `UserRepository.java` - UPDATE date utilizator
```java
@Modifying
@Transactional
@Query(value = "UPDATE users SET full_name = :fullName, email = :email WHERE user_id = :id", nativeQuery = true)
void updateUserNative(@Param("id") Long id, 
                      @Param("fullName") String fullName, 
                      @Param("email") String email);
```

**10.3** `EventRepository.java` - UPDATE status
```java
@Modifying
@Transactional
@Query(value = "UPDATE events SET status = :status WHERE event_id = :id", nativeQuery = true)
void updateStatusNative(@Param("id") Long id, @Param("status") String status);
```

**10.4** `EventRepository.java` - UPDATE arbitru
```java
@Modifying
@Transactional
@Query(value = "UPDATE events SET referee_id = :refereeId WHERE event_id = :id", nativeQuery = true)
void updateRefereeNative(@Param("id") Long id, @Param("refereeId") Long refereeId);
```

**10.5** `EventRepository.java` - UPDATE remove arbitru
```java
@Modifying
@Transactional
@Query(value = "UPDATE events SET referee_id = NULL WHERE event_id = :id", nativeQuery = true)
void removeRefereeNative(@Param("id") Long id);
```

**10.6** `LocationRepository.java` - UPDATE locatie completa
```java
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
```

**10.7** `RefereeRepository.java` - UPDATE arbitru
```java
@Modifying
@Transactional
@Query(value = "UPDATE referees SET bio = :bio, rate_per_hour = :ratePerHour, image_url = :imageUrl " +
               "WHERE referee_id = :id", nativeQuery = true)
void updateRefereeNative(@Param("id") Long id,
                         @Param("bio") String bio,
                         @Param("ratePerHour") BigDecimal ratePerHour,
                         @Param("imageUrl") String imageUrl);
```

---

# 11. DELETE Queries

**11.1** `UserRepository.java`
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM users WHERE user_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);
```

**11.2** `EventRepository.java` - DELETE participanti eveniment
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM event_participants WHERE event_id = :eventId", nativeQuery = true)
void deleteEventParticipantsNative(@Param("eventId") Long eventId);
```

**11.3** `EventRepository.java` - DELETE participant specific
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM event_participants WHERE event_id = :eventId AND user_id = :userId", nativeQuery = true)
void deleteParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);
```

**11.4** `EventRepository.java` - DELETE toate participarile user
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM event_participants WHERE user_id = :userId", nativeQuery = true)
void deleteAllParticipationsByUserIdNative(@Param("userId") Long userId);
```

**11.5** `EventRepository.java` - DELETE eveniment
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM events WHERE event_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);
```

**11.6** `EventRepository.java` - DELETE evenimente host
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM events WHERE host_user_id = :hostId", nativeQuery = true)
void deleteByHostIdNative(@Param("hostId") Long hostId);
```

**11.7** `LocationRepository.java` - DELETE relatii M:N
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM location_sports WHERE location_id = :locationId", nativeQuery = true)
void deleteLocationSportsNative(@Param("locationId") Long locationId);
```

**11.8** `LocationRepository.java` - DELETE locatie
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM locations WHERE location_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);
```

**11.9** `RefereeRepository.java` - DELETE relatii M:N
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM referee_sports WHERE referee_id = :refereeId", nativeQuery = true)
void deleteRefereeSportsNative(@Param("refereeId") Long refereeId);
```

**11.10** `RefereeRepository.java` - DELETE arbitru
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM referees WHERE referee_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);
```

**11.11** `RefereeRepository.java` - DELETE arbitru dupa user
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM referees WHERE user_id = :userId", nativeQuery = true)
void deleteByUserIdNative(@Param("userId") Long userId);
```

**11.12** `BookingRepository.java` - DELETE booking dupa user
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM bookings WHERE payer_user_id = :userId", nativeQuery = true)
void deleteByPayerUserIdNative(@Param("userId") Long userId);
```

**11.13** `BookingRepository.java` - DELETE booking dupa eveniment
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM bookings WHERE event_id = :eventId", nativeQuery = true)
void deleteByEventIdNative(@Param("eventId") Long eventId);
```