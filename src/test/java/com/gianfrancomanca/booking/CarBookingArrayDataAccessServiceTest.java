package com.gianfrancomanca.booking;

import com.gianfrancomanca.car.Brand;
import com.gianfrancomanca.car.Car;
import com.gianfrancomanca.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CarBookingArrayDataAccessServiceTest {

    private CarBookingDao underTest;
    private CarBooking booking1, booking2;
    private User marco, francesco;
    private Car focus, audi;

    @BeforeEach
    void setUp() {
        underTest = new CarBookingArrayDataAccessService();
        LocalDate today = LocalDate.now();

        marco = new User("Marco Polo", UUID.fromString("3e07bd0e-3bc8-42ae-849f-2052b7a73600"));
        francesco = new User("Francesco Totti", UUID.fromString("ba49495a-3bde-494b-96dd-9f3a668d7dfc"));

        focus = new Car(UUID.fromString("16fe24a0-fac0-400e-8e9c-14c8d0c54808"), Brand.FORD, "Focus","EF482LM", new BigDecimal("55.00"), false);
        audi = new Car(UUID.fromString("92a99f79-8dff-4d9a-89c0-3c8b67667272"), Brand.AUDI, "Q4 e-tron","GA731NP", new BigDecimal("75.00"), true);

        booking1 = new CarBooking(
                francesco.getId().toString(),
                focus.getId().toString(),
                today.minusDays(1),
                today,
                today.plusDays(2),
                BigDecimal.valueOf(100.00)
        ) ;
        booking2 = new CarBooking(
                marco.getId().toString(),
                audi.getId().toString(),
                today.minusDays(1),
                today.plusDays(3),
                today.plusDays(5),
                BigDecimal.valueOf(150.00)
        );
    }

    @Test
    @DisplayName("Should an empty list")
    void getBookingsTest1() {
        //When
        var actual = underTest.getBookings();
        //Then
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should save the booking and prove that the status is BOOKED, should return the saved bookings ")
    void saveBookingAndGetBookingsTest() {
        //when
        underTest.saveBooking(booking1);
        underTest.saveBooking(booking2);
        var actual = underTest.getBookings();
        //Then
        assertThat(actual.size()).isEqualTo(2);
        assertThat(actual.contains(booking1));
        assertThat(actual.contains(booking2));
    }

    @Test
    @DisplayName("Should return an Optional that wrap the booking with the given id and prove that the status is ACTIVE")
    void findBookingByIdTest1() {
        //given
        underTest.saveBooking(booking1);
        underTest.saveBooking(booking2);
        //When
        var bookingId = booking2.getId().toString();
        var actual = underTest.findBookingById(bookingId);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getId().toString()).isEqualTo(bookingId);
        assertThat(actual.get().getStatus()).isEqualTo(BookingStatus.BOOKED);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"null", "''", "'   '", "fhjghkjlkòllàò", "d49a3a17-13a8-4310-a37e-7f9911ff34c8"})
    @DisplayName("Should return an empty Optional with wrong booking-id")
    void findBookingByIdTest2(String wrongId) {
        //given
        underTest.saveBooking(booking1);
        underTest.saveBooking(booking2);
        //When
        var actual = underTest.findBookingById(wrongId);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return true if the booking has been deleted")
    void deleteBookingByIdTest1() {
        //given
        underTest.saveBooking(booking1);
        underTest.saveBooking(booking2);
        //When
        var actual = underTest.deleteBookingById(booking2.getId());
        //Then
        assertThat(actual).isEqualTo(true);
        assertThat(underTest.getBookings().size()).isEqualTo(2);
        assertThat(underTest.getBookings().get(1).getStatus()).isEqualTo(BookingStatus.CANCELED);
    }

    @Test
    @DisplayName("Should return false because the status of the eligible booking is COMPLETED and cannot be deleted")
    void deleteBookingByIdTest2() {
        //given
        CarBooking booking = new CarBooking(marco.getId().toString(), audi.getId().toString(), LocalDate.now().minusDays(1),
                LocalDate.now().minusDays(1), LocalDate.now().minusDays(1), BigDecimal.valueOf(100.00)
        );
        underTest.saveBooking(booking);
        //When
        var actual = underTest.deleteBookingById(booking.getId());
        //Then
        assertThat(actual).isEqualTo(false);
        assertThat(underTest.getBookings().get(0).getStatus()).isEqualTo(BookingStatus.COMPLETED);
    }

    @Test
    @DisplayName("Should return false because the status of the eligible booking is ACTIVE and cannot be deleted")
    void deleteBookingByIdTest3() {
        //given
        CarBooking booking = new CarBooking(marco.getId().toString(), audi.getId().toString(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(), BigDecimal.valueOf(100.00)
        );
        underTest.saveBooking(booking);
        //When
        var actual = underTest.deleteBookingById(booking.getId());
        //Then
        assertThat(actual).isEqualTo(false);
        assertThat(underTest.getBookings().get(0).getStatus()).isEqualTo(BookingStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should return false because the status of the eligible booking is already CANCELED")
    void deleteBookingByIdTest4() {
        //given
        underTest.saveBooking(booking2);
        underTest.deleteBookingById(booking2.getId());
        //When
        var actual = underTest.deleteBookingById(booking2.getId());
        //Then
        assertThat(actual).isEqualTo(false);
        assertThat(underTest.getBookings().get(0).getStatus()).isEqualTo(BookingStatus.CANCELED);
    }

    @Test
    @DisplayName("Should return false because provided booking-id is null")
    void deleteBookingByIdTest5() {
        //When
        var actual = underTest.deleteBookingById(null);
        //Then
        assertThat(actual).isEqualTo(false);
    }

    @Test
    @DisplayName("Should return a list of bookings that belongs to the given user-id")
    void getBookingsByUserIdTest1() {
        //given
        var userId = marco.getId().toString();
        underTest.saveBooking(booking1);
        underTest.saveBooking(booking2);
        //When
        var actual = underTest.getBookingsByUserId(userId);
        //Then
        assertThat(actual.size()).isEqualTo(1);
        assertThat(actual.get(0).getUserId().toString()).isEqualTo(userId);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"null", "''", "'   '", "fhjghkjlkòllàò", "d49a3a17-13a8-4310-a37e-7f9911ff34c8"})
    @DisplayName("Should return an empty Optional if the given user-id no exists or is no valid ")
    void getBookingsByUserIdTest2(String wrongId) {
        //given
        var userId = wrongId;
        //When
        var actual = underTest.getBookingsByUserId(userId);
        //Then
            assertThat(actual.isEmpty()).isEqualTo(true);
    }

}