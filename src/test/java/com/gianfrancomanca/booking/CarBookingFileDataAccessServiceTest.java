package com.gianfrancomanca.booking;

import com.gianfrancomanca.car.Brand;
import com.gianfrancomanca.car.Car;
import com.gianfrancomanca.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CarBookingFileDataAccessServiceTest {

    private CarBookingFileDataAccessService underTest;
    private CarBooking booking1, booking2;
    private User marco, francesco;
    private Car focus, audi;
    private ArrayList<CarBooking> bookings;
    private String bookingIdTest;
    @TempDir
    Path tempDir;
    String filepath;

    @BeforeEach
    void setUp() {
        filepath = tempDir.resolve("car-booking-file-data-source.cs").toString();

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

        bookingIdTest = booking2.getId().toString();

        bookings = new ArrayList<>();
        bookings.add(booking1);
        bookings.add(booking2);

        try (FileOutputStream fos =
                     new FileOutputStream(filepath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(bookings);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        underTest = new CarBookingFileDataAccessService(filepath);
    }

    @Test
    @DisplayName("Should return a booking list of type ArrayList")
    void getBookingsTest1()  throws RuntimeException {
        //When
        var actual = underTest.getBookings();
        //Then
        assertThat(actual.size()).isEqualTo(2);
        assertThat(actual.contains(booking1)).isEqualTo(true);
        assertThat(actual.contains(booking2)).isEqualTo(true);
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
    }

    @Test
    @DisplayName("Should an empty list of type ArrayList if there are no bookings stored")
    void getBookingsTest2() throws RuntimeException {
        bookings.clear();
        try (FileOutputStream fos =
                     new FileOutputStream(filepath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(bookings);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //When
        var actual = underTest.getBookings();
        //Then
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should an empty list of type Collection if bookings is null")
    void getBookingsTest3()throws RuntimeException {
        try (FileOutputStream fos =
                     new FileOutputStream(filepath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //When
        var actual = underTest.getBookings();
        //Then
        assertThat(actual).isExactlyInstanceOf(Collections.emptyList().getClass());
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should save the booking in the file")
    void saveBookingTest() throws RuntimeException {
        //given
        CarBooking booking = new CarBooking("2d07e394-8c68-4aa7-97ab-52d706e31f1e", "d49a3a17-13a8-4310-a37e-7f9911ff34c8,",
                LocalDate.now(), LocalDate.now(), LocalDate.now(), BigDecimal.valueOf(110.00));
        //when
        underTest.saveBooking(booking);
        //Then
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            bookings =  (ArrayList<CarBooking>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        assertThat(bookings.size()).isEqualTo(3);
        assertThat(bookings.contains(booking)).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an Optional that wrap the booking with the given booking-id")
    void findBookingByIdTest1() throws RuntimeException {
        //When
        var actual = underTest.findBookingById(bookingIdTest);
        //Then
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getId().toString()).isEqualTo(bookingIdTest);
        assertThat(actual.get().getCarID()).isEqualTo("92a99f79-8dff-4d9a-89c0-3c8b67667272");
    }

    @ParameterizedTest
    @CsvSource({
            "2b133dab-9225-49fa-8e3b-e0cf758d575",
            "kjhgfd",
            "''",
            "'    '"})
    @DisplayName("Should return empty optional if the given booking-id is not found")
    void findBookingByIdTest2 (String bookingIdIn) throws RuntimeException {
        //When
        var actual = underTest.findBookingById(bookingIdIn);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should delete a booking with status BOOKED")
    void deleteBookingByIdTest1() throws  RuntimeException {
        //When
        var actual = underTest.deleteBookingById(booking2.getId());
        //Then
        assertThat(actual).isEqualTo(true);
        assertThat(underTest.getBookings().size()).isEqualTo(2);
        assertThat(underTest.getBookings().get(1).getId().toString()).isEqualTo(bookingIdTest);
        assertThat(underTest.getBookings().get(1).getStatus()).isEqualTo(BookingStatus.CANCELED);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "2b133dab-9225-49fa-8e3b-e0cf758d575d",
            "0f1fb804-e498-48ff-bb54-6de8331c33ed",
            "ef39f24f-7a55-4637-b2a4-bd8f6a4d85d0"
    })
    @DisplayName("Should fail because the id provided valid uuid no exists")
    void deleteBookingByIdTest2(String wrongID) throws RuntimeException {
        //When
        var actual = underTest.deleteBookingById(UUID.fromString(wrongID));
        //Then
        assertThat(actual).isEqualTo(false);
        assertThat(underTest.getBookings().size()).isEqualTo(2);
        assertThat(underTest.getBookings().get(0).getStatus()).isNotEqualTo(BookingStatus.CANCELED);
        assertThat(underTest.getBookings().get(1).getStatus()).isNotEqualTo(BookingStatus.CANCELED);
    }

    @ParameterizedTest
    @EnumSource(BookingStatus.class)
    @DisplayName("Should fail because the status is Active, Completed or already Canceled")
    void deleteBookingByIdTest3(BookingStatus status) throws RuntimeException {
        if (status != BookingStatus.BOOKED) {
            CarBooking booking = new CarBooking("ef39f24f-7a55-4637-b2a4-bd8f6a4d85d0", "2d07e394-8c68-4aa7-97ab-52d706e31f1e",
                    LocalDate.now(), LocalDate.now(), LocalDate.now(), BigDecimal.valueOf(100.00));
            booking.setStatus(status);
            bookings.add(booking);
            try (FileOutputStream fos =
                         new FileOutputStream(filepath);
                 ObjectOutputStream oos = new ObjectOutputStream(fos)) {
                oos.writeObject(bookings);
            } catch (IOException e) {
            }
            //When
            var actual = underTest.deleteBookingById(booking.getId());
            //Then
            assertThat(actual).isEqualTo(false);
            assertThat(underTest.getBookings().size()).isEqualTo(3);
            assertThat(underTest.getBookings().get(2).getStatus()).isNotEqualTo(BookingStatus.BOOKED);
        }
    }

    @Test
    @DisplayName("Should fail because the Id is null")
    void deleteBookingByIdTest6() throws RuntimeException {
        //When
        var actual = underTest.deleteBookingById(null);
        //Then
        assertThat(actual).isEqualTo(false);
    }

    @Test
    @DisplayName("Should return a list of bookings with user-id provided")
    void getBookingsByUserIdTest1() throws RuntimeException {
        //When
        var actual = underTest.getBookingsByUserId(booking2.getUserId());
        //Then
        assertThat(actual.isEmpty()).isEqualTo(false);
        assertThat(actual.size()).isEqualTo(1);
        assertThat(actual.get(0).getUserId().toString()).isEqualTo(booking2.getUserId());
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"null", "''", "'   '", "no-valid-uuid", "2d07e394-8c68-4aa7-97ab-52d706e31f1e"})
    @DisplayName("Should return an empty list if the provided id is null, empty, invalid or valid but no exists")
    void getBookingsByUserIdTest2(String bookingIdTest) throws RuntimeException {
        //When
        var actual = underTest.getBookingsByUserId(bookingIdTest);
        //Then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}