
package dk.via.sep3.drivia.tier2.controller;

import dk.via.sep3.drivia.tier2.dto.response.ReservationResponse;
import dk.via.sep3.drivia.tier2.service.ReservationService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee/reservations")
public class EmployeeReservationController {

    private final ReservationService reservationService;

    public EmployeeReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable int id) {
        return reservationService.getReservation(id);
    }

    @PutMapping("/{id}/approve")
    public ReservationResponse approveReservation(@PathVariable int id) {
        return reservationService.approveReservation(id);
    }

    @PutMapping("/{id}/pickup")
    public ReservationResponse pickupReservation(@PathVariable int id) {
        return reservationService.pickupReservation(id);
    }

    @PutMapping("/{id}/return")
    public ReservationResponse returnReservation(@PathVariable int id) {
        return reservationService.returnReservation(id);
    }
}
