package dk.via.sep3.drivia.tier3.service;

import dk.via.sep3.drivia.tier3.dto.ReservationDTO;
import dk.via.sep3.drivia.tier3.entity.Customer;
import dk.via.sep3.drivia.tier3.repository.CustomerRepository;
import dk.via.sep3.drivia.tier3.entity.Reservation;
import dk.via.sep3.drivia.tier3.entity.ReservationStatus;
import dk.via.sep3.drivia.tier3.repository.ReservationRepository;
import dk.via.sep3.drivia.tier3.entity.Vehicle;
import dk.via.sep3.drivia.tier3.entity.VehicleStatus;
import dk.via.sep3.drivia.tier3.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReservationServiceImpl implements ReservationService{

    // Used as excludeId when there is no existing reservation to skip . Make it int
    private static final int NO_RESERVATION = 0;

    private static final long MINUTES_PER_DAY = 24 * 60;

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository, VehicleRepository vehicleRepository,
                                  CustomerRepository customerRepository){
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
    }

    // Everything in this method is one transaction: it is saved completely or not at all
    @Override
    @Transactional
    public ReservationDTO createReservation( int customerId, int vehicleId, LocalDateTime pickupDate, LocalDateTime returnDate ){
        validateDates(pickupDate, returnDate);
        Customer customer = findCustomer(customerId);
        Vehicle vehicle = lockVehicle(vehicleId);
        checkVehicleIsFree(vehicle, NO_RESERVATION, pickupDate, returnDate);

        Reservation reservation = new Reservation(customer, vehicle, pickupDate, returnDate,
                calculatePrice(vehicle, pickupDate, returnDate));
        return toDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional( readOnly = true )
    public ReservationDTO getReservation( int id ){
        return toDTO(findReservation(id));
    }

    @Override
    @Transactional( readOnly = true )
    public List<ReservationDTO> getAllReservations(){
        return reservationRepository.findAllByOrderByPickupDateDesc().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional( readOnly = true )
    public List<ReservationDTO> getCustomerReservations( int customerId ){
        return reservationRepository.findByCustomer_IdOrderByPickupDateDesc(customerId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional( readOnly = true )
    public ReservationDTO getCustomerReservation( int id, int customerId ){
        return toDTO(findCustomerReservation(id, customerId));
    }

    @Override
    @Transactional
    public ReservationDTO modifyReservation( int id, int customerId, int vehicleId, LocalDateTime pickupDate, LocalDateTime returnDate ){
        Reservation reservation = findCustomerReservation(id, customerId);
        if ( reservation.getStatus() != ReservationStatus.PENDING
                && reservation.getStatus() != ReservationStatus.APPROVED){
            throw new IllegalStateException("Only pending or approved reservations can be modified");
        }
        validateDates(pickupDate, returnDate);
        Vehicle vehicle = lockVehicle(vehicleId);
        checkVehicleIsFree(vehicle, id, pickupDate, returnDate);

        reservation.setVehicle(vehicle);
        reservation.setPickupDate(pickupDate);
        reservation.setReturnDate(returnDate);
        reservation.setTotalPrice(calculatePrice(vehicle, pickupDate, returnDate));
        reservation.setStatus(ReservationStatus.PENDING); // an employee approves the new details again
        return toDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationDTO cancelReservation( int id ){
        Reservation reservation = findReservation(id);
        if ( reservation.getStatus() != ReservationStatus.PENDING
                && reservation.getStatus() != ReservationStatus.APPROVED ){
            throw new IllegalStateException("Only pending or approved reservations can be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationDTO cancelCustomerReservation( int id, int customerId ){
        findCustomerReservation(id, customerId);
        return cancelReservation(id);
    }

    @Override
    @Transactional
    public ReservationDTO approveReservation( int id ){
        Reservation reservation = findReservation(id);
        checkStatus(reservation, ReservationStatus.PENDING);
        reservation.setStatus(ReservationStatus.APPROVED);
        return toDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationDTO pickupReservation( int id ){
        Reservation reservation = findReservation(id);
        checkStatus(reservation, ReservationStatus.APPROVED);
        if ( LocalDateTime.now().isBefore(reservation.getPickupDate()) ){
            throw new IllegalStateException("The car cannot be picked up before " + reservation.getPickupDate());
        }
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.getVehicle().setStatus(VehicleStatus.RENTED);
        return toDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationDTO returnReservation( int id ){
        Reservation reservation = findReservation(id);
        checkStatus(reservation, ReservationStatus.ACTIVE);
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        return toDTO(reservationRepository.save(reservation));
    }

    // Only customers can have reservations, an employee id is not found here
    private Customer findCustomer( int customerId ){
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Customer " + customerId + " not found"));
    }

    private Vehicle lockVehicle( int vehicleId ){
        return vehicleRepository.findByIdForUpdate(vehicleId)
                .orElseThrow(() -> new NoSuchElementException("Vehicle " + vehicleId + " not found"));
    }

    private void checkVehicleIsFree( Vehicle vehicle, int excludeId, LocalDateTime pickupDate, LocalDateTime returnDate ){
        if ( !vehicle.canBeReserved() ){
            throw new IllegalStateException("Vehicle " + vehicle.getId() + " cannot be reserved");
        }
        if ( reservationRepository.existsOverlapping(vehicle.getId(), excludeId, pickupDate, returnDate,
                ReservationStatus.BLOCKING) ){
            throw new IllegalStateException("Vehicle is not available for the selected period");
        }
    }

    private void validateDates( LocalDateTime pickupDate, LocalDateTime returnDate ){
        if ( pickupDate.isBefore(LocalDateTime.now()) ){
            throw new IllegalArgumentException("Pickup time cannot be in the past");
        }
        if ( !returnDate.isAfter(pickupDate) ){
            throw new IllegalArgumentException("Return time must be after pickup time");
        }
    }

    private void checkStatus( Reservation reservation, ReservationStatus expected ){
        if ( reservation.getStatus() != expected ){
            throw new IllegalStateException("Reservation is " + reservation.getStatus() + ", expected " + expected);
        }
    }

    // Every started 24 hours costs one day: 24 hours = 1 day, 25 hours = 2 days
    private int calculatePrice( Vehicle vehicle, LocalDateTime pickupDate, LocalDateTime returnDate ){
        long minutes = Duration.between(pickupDate, returnDate).toMinutes();
        int days = (int) ((minutes + MINUTES_PER_DAY - 1) / MINUTES_PER_DAY);
        return days * vehicle.getPricePerDay();
    }

    private Reservation findReservation( int id ){
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Reservation " + id + " not found"));
    }

    // Another customer's reservation is treated as not found, so its existence is not revealed
    private Reservation findCustomerReservation( int id, int customerId ){
        Reservation reservation = findReservation(id);
        if ( reservation.getCustomerId() != customerId ){
            throw new NoSuchElementException("Reservation " + id + " not found");
        }
        return reservation;
    }

    private ReservationDTO toDTO( Reservation r ){
        return new ReservationDTO(r.getId(), r.getCustomerId(), r.getVehicle().getId(), r.getVehicle().getModel(),
                r.getLocation().getId(), r.getLocation().getName(), r.getPickupDate(), r.getReturnDate(),
                r.getStatus(), r.getTotalPrice());
    }
}
