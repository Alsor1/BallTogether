/** Clasa pentru EventController
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.controller;

import com.balltogether.backend.entity.Event;
import com.balltogether.backend.entity.Users;
import com.balltogether.backend.repository.EventRepository;
import com.balltogether.backend.repository.UserRepository;
import com.balltogether.backend.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:3000")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventService eventService;

    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        // Foloseste SQL native: SELECT * FROM events
        return ResponseEntity.ok(eventRepository.findAllNative());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        // Foloseste SQL native: SELECT * FROM events WHERE id = :id
        return eventRepository.findByIdNative(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get all events for user (host or participant)
    @GetMapping("/user/{identifier}")
    public ResponseEntity<List<Event>> getEventsByUser(@PathVariable String identifier) {
        try {
            List<Event> events;
            if (identifier.matches("\\d+")) {
                Long userId = Long.parseLong(identifier);
                // Foloseste SQL native cu JOIN
                events = eventRepository.findByHostIdNative(userId);
            } else {
                // Foloseste SQL native cu JOIN
                events = eventRepository.findByHostEmailNative(identifier);
            }
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    // Invite user to event
    @PostMapping("/{eventId}/invite")
    public ResponseEntity<?> inviteUser(@PathVariable Long eventId, @RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Email is required");
            }
            
            // Verificare cu SQL native
            if (!eventRepository.existsByIdNative(eventId)) {
                return ResponseEntity.badRequest()
                    .body("Event with ID " + eventId + " not found");
            }
            
            // Cautare utilizator cu SQL native
            Optional<Users> userOpt = userRepository.findByEmailNative(email.trim());
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User with email '" + email + "' does not exist");
            }
            
            Users userToInvite = userOpt.get();

            // INSERT SQL native pentru participant
            eventRepository.insertParticipantNative(eventId, userToInvite.getId());

            return ResponseEntity.ok("User invited successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<String> createEvent(@RequestBody Event event) {
        try {
            eventService.createEvent(event);
            return ResponseEntity.ok("Event created successfully");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateEventStatus(@PathVariable Long id, @RequestParam String status) {
        // Foloseste SQL native: UPDATE events SET status = :status WHERE id = :id
        eventRepository.updateStatusNative(id, status);
        return ResponseEntity.ok("Event status updated");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        // Sterge participantii (SQL native)
        eventRepository.deleteEventParticipantsNative(id);
        // Sterge evenimentul (SQL native)
        eventRepository.deleteByIdNative(id);
        return ResponseEntity.ok("Event deleted");
    }
}