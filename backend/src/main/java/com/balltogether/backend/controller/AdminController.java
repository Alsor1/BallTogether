/** Clasa pentru AdminController
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.controller;

import com.balltogether.backend.entity.*;
import com.balltogether.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private RefereeRepository refereeRepository;

    @Autowired
    private SportRepository sportRepository;

    @Autowired
    private BookingRepository bookingRepository;


    @GetMapping("/users")
    public ResponseEntity<List<Users>> getAllUsers() {
        // Foloseste SQL native: SELECT * FROM users
        return ResponseEntity.ok(userRepository.findAllNative());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            // Foloseste SQL native pentru verificare
            Optional<Users> userOpt = userRepository.findByIdNative(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            // 1. Sterge toate booking-urile utilizatorului (SQL native)
            bookingRepository.deleteByPayerUserIdNative(id);

            // 2. Sterge toate participarile utilizatorului din evenimente (SQL native)
            eventRepository.deleteAllParticipationsByUserIdNative(id);

            // 3. Sterge referee daca exista (SQL native)
            Optional<Referee> refereeOpt = refereeRepository.findByUserIdNative(id);
            if (refereeOpt.isPresent()) {
                Referee referee = refereeOpt.get();
                // Scoate arbitrul din evenimente
                List<Event> refereeEvents = eventRepository.findByRefereeUserIdNative(id);
                for (Event event : refereeEvents) {
                    eventRepository.removeRefereeNative(event.getId());
                }
                // Sterge relatiile many-to-many cu sports (SQL native)
                refereeRepository.deleteRefereeSportsNative(referee.getId());
                // Sterge referee (SQL native)
                refereeRepository.deleteByIdNative(referee.getId());
            }

            // 4. Sterge evenimentele gazduite de utilizator (SQL native)
            List<Event> hostedEvents = eventRepository.findByHostIdNative(id);
            for (Event event : hostedEvents) {
                // Sterge booking-urile evenimentului
                bookingRepository.deleteByEventIdNative(event.getId());
                // Sterge participantii evenimentului (SQL native)
                eventRepository.deleteEventParticipantsNative(event.getId());
                // Sterge evenimentul (SQL native)
                eventRepository.deleteByIdNative(event.getId());
            }

            // 5. Sterge utilizatorul (SQL native: DELETE FROM users WHERE user_id = :id)
            userRepository.deleteByIdNative(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error deleting user: " + e.getMessage());
        }
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String newRole = payload.get("role");
            if (newRole == null || (!newRole.equals("User") && !newRole.equals("Admin") && !newRole.equals("Referee"))) {
                return ResponseEntity.badRequest().body("Invalid role. Must be 'User', 'Admin', or 'Referee'");
            }

            // Foloseste SQL native pentru verificare
            Optional<Users> userOpt = userRepository.findByIdNative(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            // UPDATE SQL native: UPDATE users SET role = :role WHERE user_id = :id
            userRepository.updateUserRoleNative(id, newRole);

            return ResponseEntity.ok("User role updated to " + newRole);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating role: " + e.getMessage());
        }
    }

    @PutMapping("/users/{id}/name")
    public ResponseEntity<?> updateUserName(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String newName = payload.get("fullName");
            if (newName == null || newName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Full name is required");
            }

            // Foloseste SQL native pentru verificare
            Optional<Users> userOpt = userRepository.findByIdNative(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            Users user = userOpt.get();
            // UPDATE SQL native: UPDATE users SET full_name = :fullName, email = :email WHERE user_id = :id
            userRepository.updateUserNative(id, newName.trim(), user.getEmail());

            return ResponseEntity.ok("User name updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating user name: " + e.getMessage());
        }
    }


    @GetMapping("/referees")
    public ResponseEntity<List<Referee>> getAllReferees() {
        // Foloseste SQL native cu JOIN
        return ResponseEntity.ok(refereeRepository.findAllWithUserNative());
    }

    @PostMapping("/referees")
    public ResponseEntity<?> makeUserReferee(@RequestBody Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            String bio = (String) payload.getOrDefault("bio", "");
            Double ratePerHour = Double.valueOf(payload.getOrDefault("ratePerHour", 50.0).toString());
            String imageUrl = (String) payload.getOrDefault("imageUrl", "");

            // Verificare cu SQL native
            Optional<Users> userOpt = userRepository.findByIdNative(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            Optional<Referee> existingReferee = refereeRepository.findByUserIdNative(userId);
            if (existingReferee.isPresent()) {
                return ResponseEntity.badRequest().body("User is already a referee");
            }

            // UPDATE SQL native pentru rol
            userRepository.updateUserRoleNative(userId, "Referee");

            // INSERT SQL native pentru referee
            refereeRepository.insertRefereeNative(userId, bio, BigDecimal.valueOf(ratePerHour), imageUrl);
            
            // Obtine ID-ul referee-ului nou creat
            Long refereeId = refereeRepository.getLastInsertedId();

            // INSERT SQL native pentru sporturile arbitrului (many-to-many)
            if (payload.containsKey("sportIds")) {
                @SuppressWarnings("unchecked")
                List<Integer> sportIds = (List<Integer>) payload.get("sportIds");
                for (Integer sportId : sportIds) {
                    refereeRepository.insertRefereeSportNative(refereeId, sportId.longValue());
                }
            }

            return ResponseEntity.ok("User is now a referee");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error creating referee: " + e.getMessage());
        }
    }

    @DeleteMapping("/referees/{id}")
    public ResponseEntity<?> revokeReferee(@PathVariable Long id) {
        try {
            // Verificare cu SQL native
            Optional<Referee> refereeOpt = refereeRepository.findByIdNative(id);
            if (refereeOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Referee not found");
            }

            Referee referee = refereeOpt.get();
            Long userId = referee.getUser().getId();
            
            // UPDATE SQL native pentru a scoate arbitrul din evenimente
            List<Event> events = eventRepository.findByRefereeUserIdNative(userId);
            for (Event event : events) {
                eventRepository.removeRefereeNative(event.getId());
            }

            // UPDATE SQL native pentru rol utilizator
            userRepository.updateUserRoleNative(userId, "User");

            // DELETE SQL native pentru relatia many-to-many cu sports
            refereeRepository.deleteRefereeSportsNative(id);
            
            // DELETE SQL native pentru referee
            refereeRepository.deleteByIdNative(id);
            
            return ResponseEntity.ok("Referee status revoked");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error revoking referee: " + e.getMessage());
        }
    }


    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        // Foloseste SQL native: SELECT * FROM events
        return ResponseEntity.ok(eventRepository.findAllNative());
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        try {
            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(id)) {
                return ResponseEntity.badRequest().body("Event not found");
            }
            // Sterge participantii (SQL native)
            eventRepository.deleteEventParticipantsNative(id);
            // DELETE SQL native: DELETE FROM events WHERE id = :id
            eventRepository.deleteByIdNative(id);
            return ResponseEntity.ok("Event deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error deleting event: " + e.getMessage());
        }
    }

    @PostMapping("/events/{eventId}/participants")
    public ResponseEntity<?> addParticipant(@PathVariable Long eventId, @RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Email is required");
            }

            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(eventId)) {
                return ResponseEntity.badRequest().body("Event not found");
            }

            Optional<Users> userOpt = userRepository.findByEmailNative(email.trim());
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            Users user = userOpt.get();

            // INSERT SQL native pentru participant
            eventRepository.insertParticipantNative(eventId, user.getId());

            return ResponseEntity.ok("Participant added successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error adding participant: " + e.getMessage());
        }
    }

    @DeleteMapping("/events/{eventId}/participants/{userId}")
    public ResponseEntity<?> removeParticipant(@PathVariable Long eventId, @PathVariable Long userId) {
        try {
            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(eventId)) {
                return ResponseEntity.badRequest().body("Event not found");
            }

            // DELETE SQL native pentru participant
            eventRepository.deleteParticipantNative(eventId, userId);
            return ResponseEntity.ok("Participant removed successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error removing participant: " + e.getMessage());
        }
    }

    @PutMapping("/events/{id}/status")
    public ResponseEntity<?> updateEventStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String status = payload.get("status");
            if (status == null) {
                return ResponseEntity.badRequest().body("Status is required");
            }

            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(id)) {
                return ResponseEntity.badRequest().body("Event not found");
            }

            // UPDATE SQL native: UPDATE events SET status = :status WHERE id = :id
            eventRepository.updateStatusNative(id, status);

            return ResponseEntity.ok("Event status updated to " + status);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating status: " + e.getMessage());
        }
    }

    @PutMapping("/events/{id}/referee")
    public ResponseEntity<?> updateEventReferee(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(id)) {
                return ResponseEntity.badRequest().body("Event not found");
            }

            // Daca refereeId este null sau 0, scoate arbitrul
            if (!payload.containsKey("refereeId") || payload.get("refereeId") == null) {
                eventRepository.removeRefereeNative(id);
                return ResponseEntity.ok("Referee removed from event");
            }

            Long refereeId = Long.valueOf(payload.get("refereeId").toString());
            
            if (refereeId == 0) {
                eventRepository.removeRefereeNative(id);
                return ResponseEntity.ok("Referee removed from event");
            }

            // Verificare referee exista
            Optional<Referee> refereeOpt = refereeRepository.findByIdNative(refereeId);
            if (refereeOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Referee not found");
            }

            // UPDATE SQL native: UPDATE events SET referee_id = :refereeId WHERE id = :id
            eventRepository.updateRefereeNative(id, refereeId);

            return ResponseEntity.ok("Referee assigned to event successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating referee: " + e.getMessage());
        }
    }

    @GetMapping("/locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        // Foloseste SQL native cu JOIN
        return ResponseEntity.ok(locationRepository.findAllLocationsNative());
    }

    @PostMapping("/locations")
    public ResponseEntity<?> createLocation(@RequestBody Map<String, Object> payload) {
        try {
            String name = (String) payload.get("name");
            String address = (String) payload.get("address");
            Double price = Double.valueOf(payload.getOrDefault("price", 0).toString());
            Integer capacity = Integer.valueOf(payload.getOrDefault("capacity", 10).toString());
            Double latitude = Double.valueOf(payload.getOrDefault("latitude", 0).toString());
            Double longitude = Double.valueOf(payload.getOrDefault("longitude", 0).toString());
            String imageUrl = (String) payload.getOrDefault("imageUrl", "");

            // INSERT SQL native pentru location
            locationRepository.insertLocationNative(name, address, price, capacity, latitude, longitude, imageUrl);
            
            // Obtine ID-ul locatiei nou create
            Long locationId = locationRepository.getLastInsertedId();

            // INSERT SQL native pentru sporturile locatiei (many-to-many)
            if (payload.containsKey("sportIds")) {
                @SuppressWarnings("unchecked")
                List<Integer> sportIds = (List<Integer>) payload.get("sportIds");
                for (Integer sportId : sportIds) {
                    locationRepository.insertLocationSportNative(locationId, sportId.longValue());
                }
            }

            return ResponseEntity.ok("Location created successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error creating location: " + e.getMessage());
        }
    }

    @PutMapping("/locations/{id}")
    public ResponseEntity<?> updateLocation(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            // Verificare cu SQL native
            Optional<Location> locationOpt = locationRepository.findByIdNative(id);
            if (locationOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Location not found");
            }

            Location location = locationOpt.get();
            
            String name = payload.containsKey("name") ? (String) payload.get("name") : location.getName();
            String address = payload.containsKey("address") ? (String) payload.get("address") : location.getAddress();
            Double price = payload.containsKey("price") ? Double.valueOf(payload.get("price").toString()) : location.getPrice();
            Integer capacity = payload.containsKey("capacity") ? Integer.valueOf(payload.get("capacity").toString()) : location.getPlayers();
            Double latitude = payload.containsKey("latitude") ? Double.valueOf(payload.get("latitude").toString()) : location.getLatitude();
            Double longitude = payload.containsKey("longitude") ? Double.valueOf(payload.get("longitude").toString()) : location.getLongitude();
            String imageUrl = payload.containsKey("imageUrl") ? (String) payload.get("imageUrl") : location.getImageUrl();

            // UPDATE SQL native
            locationRepository.updateLocationNative(id, name, address, price, capacity, latitude, longitude, imageUrl);

            // Actualizeaza sporturile daca sunt specificate
            if (payload.containsKey("sportIds")) {
                // DELETE sports existente (SQL native)
                locationRepository.deleteLocationSportsNative(id);
                
                // INSERT sporturi noi (SQL native)
                @SuppressWarnings("unchecked")
                List<Integer> sportIds = (List<Integer>) payload.get("sportIds");
                for (Integer sportId : sportIds) {
                    locationRepository.insertLocationSportNative(id, sportId.longValue());
                }
            }

            return ResponseEntity.ok("Location updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating location: " + e.getMessage());
        }
    }

    @DeleteMapping("/locations/{id}")
    public ResponseEntity<?> deleteLocation(@PathVariable Long id) {
        try {
            // Verificare cu SQL native
            if (!locationRepository.existsByIdNative(id)) {
                return ResponseEntity.badRequest().body("Location not found");
            }

            List<Event> eventsAtLocation = eventRepository.findByLocationIdNative(id);
            if (!eventsAtLocation.isEmpty()) {
                return ResponseEntity.badRequest().body("Cannot delete location: it has " + eventsAtLocation.size() + " events scheduled. Delete those events first.");
            }

            // DELETE relatia many-to-many cu sports (SQL native)
            locationRepository.deleteLocationSportsNative(id);
            
            // DELETE SQL native: DELETE FROM locations WHERE location_id = :id
            locationRepository.deleteByIdNative(id);
            return ResponseEntity.ok("Location deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error deleting location: " + e.getMessage());
        }
    }

    @GetMapping("/sports")
    public ResponseEntity<List<Sport>> getAllSports() {
        // Foloseste SQL native: SELECT * FROM sports
        return ResponseEntity.ok(sportRepository.findAllNative());
    }

    @GetMapping("/stats/users-by-role")
    public ResponseEntity<List<Object[]>> getUsersByRole() {
        // Query cu GROUP BY: SELECT role, COUNT(*) FROM users GROUP BY role
        return ResponseEntity.ok(userRepository.countUsersByRole());
    }

    @GetMapping("/stats/events-by-location")
    public ResponseEntity<List<Object[]>> getEventsByLocation() {
        // Query cu JOIN si GROUP BY
        return ResponseEntity.ok(eventRepository.countEventsByLocation());
    }

    @GetMapping("/stats/events-by-status")
    public ResponseEntity<List<Object[]>> getEventsByStatus() {
        // Query cu GROUP BY: SELECT status, COUNT(*) FROM events GROUP BY status
        return ResponseEntity.ok(eventRepository.countEventsByStatus());
    }

    @GetMapping("/stats/average-event-duration")
    public ResponseEntity<Double> getAverageEventDuration() {
        // Query cu AVG
        return ResponseEntity.ok(eventRepository.getAverageEventDuration());
    }

    @GetMapping("/stats/average-location-price")
    public ResponseEntity<Double> getAverageLocationPrice() {
        // Query cu AVG: SELECT AVG(price_per_hour) FROM locations
        return ResponseEntity.ok(locationRepository.getAveragePrice());
    }

    @GetMapping("/stats/locations-above-average")
    public ResponseEntity<List<Location>> getLocationsAboveAveragePrice() {
        // Query cu SUBQUERY
        return ResponseEntity.ok(locationRepository.findLocationsAboveAveragePrice());
    }

    @GetMapping("/stats/referees-above-average")
    public ResponseEntity<List<Referee>> getRefereesAboveAverageRate() {
        // Query cu SUBQUERY
        return ResponseEntity.ok(refereeRepository.findRefereesAboveAverageRate());
    }

    @GetMapping("/stats/popular-locations")
    public ResponseEntity<List<Event>> getEventsAtPopularLocations() {
        // Query cu SUBQUERY complex
        return ResponseEntity.ok(eventRepository.findEventsAtPopularLocations());
    }

    @GetMapping("/stats/total-hours-by-location")
    public ResponseEntity<List<Object[]>> getTotalHoursByLocation() {
        // Query cu SUM si GROUP BY
        return ResponseEntity.ok(eventRepository.getTotalHoursByLocation());
    }

    // Endpoint NOU adăugat pentru a rezolva problema ActiveHostsPage
    // Se bazează pe query-ul 6.2 din documentația SQL
    @GetMapping("/stats/active-hosts")
    public ResponseEntity<?> getActiveHosts() {
        // Presupunem un prag de minim 2 evenimente pentru a fi "activ"
        return ResponseEntity.ok(eventRepository.findActiveHosts(2));
    }

    @GetMapping("/stats/top-locations-by-month")
    public ResponseEntity<List<Object[]>> getTopLocationsByMonth(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(locationRepository.findTop5LocationsByHoursForMonth(year, month));
    }
}

