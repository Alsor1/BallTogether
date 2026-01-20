/** Clasa pentru BookingController
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.controller;

import com.balltogether.backend.dto.BookingRequest;
import com.balltogether.backend.entity.*;
import com.balltogether.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    @Autowired private EventRepository eventRepository;
    @Autowired private LocationRepository locationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RefereeRepository refereeRepository;

    @GetMapping("/occupied/{locationId}")
    public ResponseEntity<List<Event>> getOccupiedSlots(@PathVariable Long locationId) {
        // Foloseste SQL native cu JOIN
        return ResponseEntity.ok(eventRepository.findFutureEventsByLocationNative(locationId, LocalDateTime.now()));
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        try {
            LocalDateTime start = LocalDateTime.parse(request.getStartTime());
            LocalDateTime end = LocalDateTime.parse(request.getEndTime());

            // Verificare suprapunere cu SQL native
            boolean isOccupied = eventRepository.existsOverlappingEventNative(request.getLocationId(), start, end);
            if (isOccupied) {
                return ResponseEntity.badRequest().body("Selected time slot is already booked.");
            }

            // Verificare utilizator cu SQL native
            Optional<Users> hostOpt = userRepository.findByIdNative(request.getUserId());
            if (hostOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            // Verificare locatie cu SQL native
            Optional<Location> locationOpt = locationRepository.findByIdNative(request.getLocationId());
            if (locationOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Location not found");
            }

            // Verifica si seteaza arbitrul daca e specificat
            Long refereeId = null;
            if (request.getRefereeId() != null) {
                // Verificare disponibilitate arbitru cu SQL native
                boolean refereeIsBusy = eventRepository.existsOverlappingEventForRefereeNative(
                        request.getRefereeId(), start, end);
                if (refereeIsBusy) {
                    return ResponseEntity.badRequest().body("Selected referee is not available during this time slot.");
                }
                
                Optional<Referee> refereeOpt = refereeRepository.findByIdNative(request.getRefereeId());
                if (refereeOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("Referee not found");
                }
                refereeId = request.getRefereeId();
            }
            
            // INSERT SQL native pentru eveniment
            if (refereeId != null) {
                // Cu arbitru
                eventRepository.insertEventWithRefereeNative(
                    request.getUserId(),
                    request.getLocationId(),
                    request.getSportId() != null ? request.getSportId() : 1L,  // Default sport ID
                    refereeId,
                    start,
                    end,
                    "PLANNED"
                );
            } else {
                // Fara arbitru
                eventRepository.insertEventNative(
                    request.getUserId(),
                    request.getLocationId(),
                    request.getSportId() != null ? request.getSportId() : 1L,  // Default sport ID
                    start,
                    end,
                    "PLANNED"
                );
            }
            
            // Obtine ID-ul evenimentului nou creat
            Long newEventId = eventRepository.getLastInsertedId();
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Booking confirmed!");
            response.put("eventId", newEventId);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Booking failed: " + e.getMessage());
        }
    }
}