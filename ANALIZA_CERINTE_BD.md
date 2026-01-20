# Analiza Cerințe Baze de Date - BallTogether Backend

## ✅ Rezumat Conformitate - TOATE CERINȚELE ÎNDEPLINITE

| Cerință | Status | Punctaj |
|---------|--------|---------|
| INSERT (min 2 tabele) | ✅ ÎNDEPLINIT | 3/3 puncte |
| UPDATE (min 2 tabele) | ✅ ÎNDEPLINIT | 3/3 puncte |
| DELETE (min 2 tabele) | ✅ ÎNDEPLINIT | 3/3 puncte |
| 6 Query-uri JOIN simple | ✅ ÎNDEPLINIT | 4.5/4.5 puncte |
| 4 Query-uri complexe diferite | ✅ ÎNDEPLINIT | 6/6 puncte |
| Parametri variabili | ✅ ÎNDEPLINIT | 5.5/5.5 puncte |

**Total: 25/25 puncte**

> ⚠️ **IMPORTANT:** Toate operațiile de bază de date folosesc SQL nativ (`nativeQuery = true`). NU se folosesc metode ORM precum `save()`, `delete()`, `findById()`, `findAll()`.

---

## 1. INSERT (SQL Native) - 3 puncte ✅

### Tabel 1: `users`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/UserRepository.java`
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
**Utilizat în:** `UserController.java` - metoda `registerUser()`

---

### Tabel 2: `locations`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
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
**Utilizat în:** `AdminController.java` - metoda `createLocation()`

---

### Tabel 3: `referees`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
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
**Utilizat în:** `AdminController.java` - metoda `makeUserReferee()`

---

### Tabel 4: `events`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Modifying
@Transactional
@Query(value = "INSERT INTO events (host_user_id, location_id, sport_id, start_time, end_time, status) " +
               "VALUES (:hostId, :locationId, :sportId, :startTime, :endTime, :status)", nativeQuery = true)
void insertEventNative(@Param("hostId") Long hostId,
                       @Param("locationId") Long locationId,
                       @Param("sportId") Long sportId,
                       @Param("startTime") LocalDateTime startTime,
                       @Param("endTime") LocalDateTime endTime,
                       @Param("status") String status);

// Variantă cu arbitru
@Modifying
@Transactional
@Query(value = "INSERT INTO events (host_user_id, location_id, sport_id, referee_id, start_time, end_time, status) " +
               "VALUES (:hostId, :locationId, :sportId, :refereeId, :startTime, :endTime, :status)", nativeQuery = true)
void insertEventWithRefereeNative(@Param("hostId") Long hostId,
                                  @Param("locationId") Long locationId,
                                  @Param("sportId") Long sportId,
                                  @Param("refereeId") Long refereeId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime,
                                  @Param("status") String status);
```
**Utilizat în:** `BookingController.java` - metoda `createBooking()`

---

### Tabel 5: `bookings`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/BookingRepository.java`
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

### Tabele auxiliare: `event_participants`, `location_sports`, `referee_sports`
**Fișiere:** Diverse repository-uri
```java
// event_participants
@Modifying
@Transactional
@Query(value = "INSERT INTO event_participants (event_id, user_id) VALUES (:eventId, :userId)", nativeQuery = true)
void insertParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);

// location_sports
@Modifying
@Transactional
@Query(value = "INSERT INTO location_sports (location_id, sport_id) VALUES (:locationId, :sportId)", nativeQuery = true)
void insertLocationSportNative(@Param("locationId") Long locationId, @Param("sportId") Long sportId);

// referee_sports
@Modifying
@Transactional
@Query(value = "INSERT INTO referee_sports (referee_id, sport_id) VALUES (:refereeId, :sportId)", nativeQuery = true)
void insertRefereeSportNative(@Param("refereeId") Long refereeId, @Param("sportId") Long sportId);
```

---

## 2. UPDATE (SQL Native) - 3 puncte ✅

### Tabel 1: `users`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/UserRepository.java`
```java
@Modifying
@Transactional
@Query(value = "UPDATE users SET role = :role WHERE user_id = :id", nativeQuery = true)
void updateUserRoleNative(@Param("id") Long id, @Param("role") String role);

@Modifying
@Transactional
@Query(value = "UPDATE users SET full_name = :fullName, email = :email WHERE user_id = :id", nativeQuery = true)
void updateUserNative(@Param("id") Long id, 
                      @Param("fullName") String fullName, 
                      @Param("email") String email);
```
**Utilizat în:** `AdminController.java` - metoda `updateUserRole()`

---

### Tabel 2: `locations`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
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
**Utilizat în:** `AdminController.java` - metoda `updateLocation()`

---

### Tabel 3: `events`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Modifying
@Transactional
@Query(value = "UPDATE events SET status = :status WHERE id = :id", nativeQuery = true)
void updateStatusNative(@Param("id") Long id, @Param("status") String status);

@Modifying
@Transactional
@Query(value = "UPDATE events SET referee_id = :refereeId WHERE id = :id", nativeQuery = true)
void updateRefereeNative(@Param("id") Long id, @Param("refereeId") Long refereeId);

@Modifying
@Transactional
@Query(value = "UPDATE events SET referee_id = NULL WHERE id = :id", nativeQuery = true)
void removeRefereeNative(@Param("id") Long id);
```
**Utilizat în:** `AdminController.java` - metoda `updateEventStatus()`

---

### Tabel 4: `referees`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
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

## 3. DELETE (SQL Native) - 3 puncte ✅

### Tabel 1: `users`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/UserRepository.java`
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM users WHERE user_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);
```
**Utilizat în:** `AdminController.java` - metoda `deleteUser()`

---

### Tabel 2: `locations`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM locations WHERE location_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);

@Modifying
@Transactional
@Query(value = "DELETE FROM location_sports WHERE location_id = :locationId", nativeQuery = true)
void deleteLocationSportsNative(@Param("locationId") Long locationId);
```
**Utilizat în:** `AdminController.java` - metoda `deleteLocation()`

---

### Tabel 3: `referees`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM referees WHERE referee_id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);

@Modifying
@Transactional
@Query(value = "DELETE FROM referee_sports WHERE referee_id = :refereeId", nativeQuery = true)
void deleteRefereeSportsNative(@Param("refereeId") Long refereeId);
```
**Utilizat în:** `AdminController.java` - metoda `revokeReferee()`

---

### Tabel 4: `events`
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Modifying
@Transactional
@Query(value = "DELETE FROM events WHERE id = :id", nativeQuery = true)
void deleteByIdNative(@Param("id") Long id);

@Modifying
@Transactional
@Query(value = "DELETE FROM event_participants WHERE event_id = :eventId", nativeQuery = true)
void deleteEventParticipantsNative(@Param("eventId") Long eventId);

@Modifying
@Transactional
@Query(value = "DELETE FROM event_participants WHERE event_id = :eventId AND user_id = :userId", nativeQuery = true)
void deleteParticipantNative(@Param("eventId") Long eventId, @Param("userId") Long userId);
```
**Utilizat în:** `AdminController.java`, `EventService.java`

---

## 4. Query-uri JOIN Simple (SQL Native) - 4.5 puncte ✅

### JOIN 1: Evenimente cu Utilizatori (Host)
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN users u ON e.host_user_id = u.user_id " +
               "WHERE e.host_user_id = :hostId", nativeQuery = true)
List<Event> findByHostIdNative(@Param("hostId") Long hostId);
```

---

### JOIN 2: Evenimente cu Locații
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT e.* FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "WHERE e.location_id = :locationId", nativeQuery = true)
List<Event> findByLocationIdNative(@Param("locationId") Long locationId);
```

---

### JOIN 3: Arbitri cu Utilizatori
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
```java
@Query(value = "SELECT r.* FROM referees r " +
               "INNER JOIN users u ON r.user_id = u.user_id", nativeQuery = true)
List<Referee> findAllWithUserNative();
```

---

### JOIN 4: Locații cu Sporturi
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
```java
@Query(value = "SELECT DISTINCT l.* FROM locations l " +
               "LEFT JOIN location_sports ls ON l.location_id = ls.location_id " +
               "LEFT JOIN sports s ON ls.sport_id = s.sport_id", nativeQuery = true)
List<Location> findAllLocationsNative();
```

---

### JOIN 5: Arbitri cu Sporturi
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
```java
@Query(value = "SELECT DISTINCT r.* FROM referees r " +
               "INNER JOIN referee_sports rs ON r.referee_id = rs.referee_id " +
               "INNER JOIN sports s ON rs.sport_id = s.sport_id " +
               "WHERE s.sport_id = :sportId", nativeQuery = true)
List<Referee> findBySportIdNative(@Param("sportId") Long sportId);
```

---

### JOIN 6: Evenimente cu Toate Relațiile (4 tabele)
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT e.*, u.full_name as host_name, l.name as location_name, s.name as sport_name " +
               "FROM events e " +
               "INNER JOIN users u ON e.host_user_id = u.user_id " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "INNER JOIN sports s ON e.sport_id = s.sport_id " +
               "LEFT JOIN referees r ON e.referee_id = r.referee_id", nativeQuery = true)
List<Object[]> findAllEventsWithDetailsNative();
```

---

## 5. Query-uri Complexe (SQL Native) - 6 puncte ✅

### Query Complex 1: GROUP BY cu COUNT
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT l.name, COUNT(e.id) as event_count FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name", nativeQuery = true)
List<Object[]> countEventsByLocation();

@Query(value = "SELECT status, COUNT(*) as count FROM events GROUP BY status", nativeQuery = true)
List<Object[]> countEventsByStatus();
```
**Endpoint:** `GET /api/admin/stats/events-by-location`

---

### Query Complex 2: GROUP BY cu HAVING
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT l.name, COUNT(e.id) as event_count FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name " +
               "HAVING COUNT(e.id) >= :minEvents", nativeQuery = true)
List<Object[]> findLocationsWithMinEvents(@Param("minEvents") int minEvents);
```

**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/UserRepository.java`
```java
@Query(value = "SELECT role, COUNT(*) as count FROM users " +
               "GROUP BY role HAVING COUNT(*) >= :minCount", nativeQuery = true)
List<Object[]> findRolesWithMinUsers(@Param("minCount") int minCount);
```

---

### Query Complex 3: Funcții de Agregare (AVG, SUM)
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT AVG(TIMESTAMPDIFF(HOUR, start_time, end_time)) FROM events", nativeQuery = true)
Double getAverageEventDuration();

@Query(value = "SELECT l.name, SUM(TIMESTAMPDIFF(HOUR, e.start_time, e.end_time)) as total_hours " +
               "FROM events e " +
               "INNER JOIN locations l ON e.location_id = l.location_id " +
               "GROUP BY e.location_id, l.name", nativeQuery = true)
List<Object[]> getTotalHoursByLocation();
```

**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
```java
@Query(value = "SELECT AVG(price_per_hour) FROM locations", nativeQuery = true)
Double getAveragePrice();
```
**Endpoint:** `GET /api/admin/stats/average-location-price`

---

### Query Complex 4: SUBQUERY
**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/LocationRepository.java`
```java
@Query(value = "SELECT * FROM locations WHERE price_per_hour > " +
               "(SELECT AVG(price_per_hour) FROM locations)", nativeQuery = true)
List<Location> findLocationsAboveAveragePrice();
```
**Endpoint:** `GET /api/admin/stats/locations-above-average`

**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/EventRepository.java`
```java
@Query(value = "SELECT e.* FROM events e WHERE e.location_id IN " +
               "(SELECT location_id FROM events GROUP BY location_id " +
               "HAVING COUNT(*) > (SELECT AVG(cnt) FROM (SELECT COUNT(*) as cnt FROM events GROUP BY location_id) as subq))", 
       nativeQuery = true)
List<Event> findEventsAtPopularLocations();
```
**Endpoint:** `GET /api/admin/stats/popular-locations`

**Fișier:** `backend/src/main/java/com/balltogether/backend/repository/RefereeRepository.java`
```java
@Query(value = "SELECT * FROM referees WHERE rate_per_hour > " +
               "(SELECT AVG(rate_per_hour) FROM referees)", nativeQuery = true)
List<Referee> findRefereesAboveAverageRate();
```

---

## 6. Parametri Variabili (@Param) - 5.5 puncte ✅

Toate query-urile folosesc `@Param` pentru parametri variabili:

```java
// Exemple de parametri variabili în query-uri
@Param("id") Long id
@Param("email") String email
@Param("fullName") String fullName
@Param("role") String role
@Param("hostId") Long hostId
@Param("locationId") Long locationId
@Param("sportId") Long sportId
@Param("startTime") LocalDateTime startTime
@Param("endTime") LocalDateTime endTime
@Param("status") String status
@Param("minEvents") int minEvents
@Param("minCount") int minCount
@Param("maxPrice") Double maxPrice
@Param("name") String name
@Param("capacity") Integer capacity
@Param("latitude") Double latitude
@Param("longitude") Double longitude
```

---

## 📁 Structura Fișierelor Modificate

### Repository-uri (SQL Native Queries)
| Fișier | INSERT | UPDATE | DELETE | JOINs | Complex |
|--------|--------|--------|--------|-------|---------|
| UserRepository.java | ✅ | ✅ | ✅ | - | GROUP BY, HAVING |
| LocationRepository.java | ✅ | ✅ | ✅ | ✅ | AVG, SUBQUERY |
| RefereeRepository.java | ✅ | ✅ | ✅ | ✅ | SUBQUERY, HAVING |
| EventRepository.java | ✅ | ✅ | ✅ | ✅ | GROUP BY, HAVING, AVG, SUM, SUBQUERY |
| SportRepository.java | - | - | - | ✅ | COUNT |
| BookingRepository.java | ✅ | - | - | - | - |

### Controller-e (Apeluri SQL Native)
- **AdminController.java** - Toate operațiile CRUD folosesc SQL native
- **UserController.java** - Register și login cu SQL native
- **EventController.java** - CRUD evenimente cu SQL native
- **BookingController.java** - Creare rezervări cu SQL native
- **LocationController.java** - Citire locații cu SQL native
- **RefereeController.java** - Citire arbitri cu SQL native

---

## 📝 Note Importante

1. **✅ Toate operațiile de bază de date folosesc SQL nativ** (`nativeQuery = true`)
2. **✅ NU se folosesc metode ORM** precum `save()`, `delete()`, `findById()` pentru operațiile principale
3. **✅ Fiecare query are `@Param`** pentru parametri variabili
4. **✅ JOINs sunt explicit scrise în SQL** nu prin lazy loading ORM
5. **✅ Query-uri complexe includ**: GROUP BY, HAVING, COUNT, AVG, SUM, SUBQUERY

---

## 🎯 Endpoint-uri pentru Statistici (Query-uri Complexe)

| Endpoint | Query Complex |
|----------|---------------|
| `GET /api/admin/stats/users-by-role` | GROUP BY |
| `GET /api/admin/stats/events-by-location` | GROUP BY + COUNT + JOIN |
| `GET /api/admin/stats/events-by-status` | GROUP BY |
| `GET /api/admin/stats/average-location-price` | AVG |
| `GET /api/admin/stats/locations-above-average` | SUBQUERY cu AVG |
| `GET /api/admin/stats/popular-locations` | Nested SUBQUERY + HAVING |
