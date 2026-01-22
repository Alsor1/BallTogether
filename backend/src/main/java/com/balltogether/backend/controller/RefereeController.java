/** Clasa pentru RefereeController
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.controller;

import com.balltogether.backend.dto.RefereeDTO;
import com.balltogether.backend.entity.Referee;
import com.balltogether.backend.entity.Sport;
import com.balltogether.backend.repository.EventRepository;
import com.balltogether.backend.repository.RefereeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/referees")
@CrossOrigin(origins = "http://localhost:3000")
public class RefereeController {

    @Autowired
    private RefereeRepository refereeRepository;

    @Autowired
    private EventRepository eventRepository;

    @GetMapping
    public ResponseEntity<List<RefereeDTO>> getAllReferees() {
        // Foloseste SQL native cu JOIN: SELECT r.* FROM referees r INNER JOIN users u ON r.user_id = u.user_id
        List<Referee> referees = refereeRepository.findAllWithUserNative();
        return ResponseEntity.ok(convertToDTO(referees, null));
    }

    // Get available referees for time range
    @GetMapping("/available")
    public ResponseEntity<List<RefereeDTO>> getAvailableReferees(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        
        LocalDateTime start = LocalDateTime.parse(startTime);
        LocalDateTime end = LocalDateTime.parse(endTime);
        
        // Foloseste SQL native: SELECT DISTINCT referee_id FROM events WHERE ...
        List<Long> busyRefereeIds = eventRepository.findBusyRefereeIdsNative(start, end);
        
        // Foloseste SQL native cu JOIN
        List<Referee> allReferees = refereeRepository.findAllWithUserNative();
        List<Referee> availableReferees = allReferees.stream()
                .filter(ref -> !busyRefereeIds.contains(ref.getId()))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(convertToDTO(availableReferees, busyRefereeIds));
    }
    // Get referee by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getRefereeByUserId(@PathVariable Long userId) {
        Optional<Referee> refereeOpt = refereeRepository.findByUserIdNative(userId);
        if (refereeOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Referee referee = refereeOpt.get();
        List<String> sportNames = referee.getSports().stream()
                .map(Sport::getName)
                .collect(Collectors.toList());
        
        RefereeDTO dto = new RefereeDTO(
            referee.getId(),
            referee.getUser() != null ? referee.getUser().getFullName() : "Unknown",
            sportNames,
            referee.getBio(),
            referee.getRatePerHour(),
            referee.getImageUrl()
        );
        return ResponseEntity.ok(dto);
    }

    // Update referee bio (for logged-in referee)
    @PutMapping("/user/{userId}/bio")
    public ResponseEntity<?> updateRefereeBio(@PathVariable Long userId, @RequestBody Map<String, Object> payload) {
        try {
            // Verificare referee exista pentru acest user
            Optional<Referee> refereeOpt = refereeRepository.findByUserIdNative(userId);
            if (refereeOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Referee not found for this user");
            }

            Referee referee = refereeOpt.get();
            
            String bio = payload.containsKey("bio") ? (String) payload.get("bio") : referee.getBio();
            BigDecimal ratePerHour = payload.containsKey("ratePerHour") 
                ? new BigDecimal(payload.get("ratePerHour").toString()) 
                : referee.getRatePerHour();
            String imageUrl = payload.containsKey("imageUrl") ? (String) payload.get("imageUrl") : referee.getImageUrl();

            // UPDATE SQL native
            refereeRepository.updateRefereeNative(
                referee.getId(), 
                bio, 
                ratePerHour, 
                imageUrl
            );

            return ResponseEntity.ok("Referee profile updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error updating referee profile: " + e.getMessage());
        }
    }
    private List<RefereeDTO> convertToDTO(List<Referee> referees, List<Long> busyIds) {
        return referees.stream().map(referee -> {
            List<String> sportNames = referee.getSports().stream()
                    .map(Sport::getName)
                    .collect(Collectors.toList());

            String fullName = (referee.getUser() != null) ? referee.getUser().getFullName() : "Unknown Referee";

            return new RefereeDTO(
                referee.getId(),
                fullName,
                sportNames,
                referee.getBio(),
                referee.getRatePerHour(),
                referee.getImageUrl()
            );
        }).collect(Collectors.toList());
    }
}