package com.gianfrancomanca.booking;

import com.gianfrancomanca.car.Brand;
import com.gianfrancomanca.car.Car;
import com.gianfrancomanca.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarBookingServiceTest {

    @Mock
    private  CarBookingDao carBookingDao;
    @InjectMocks
    private  CarBookingService underTest;

    List<CarBooking> bookings = new ArrayList<>();
    List<Car> cars = new ArrayList<>();
    List<User> users = new ArrayList<>();

    @BeforeEach
    void setUp() {
        var today = LocalDate.now();
        User marco = new User("Marco Polo", UUID.fromString("3e07bd0e-3bc8-42ae-849f-2052b7a73600"));
        User francesco = new User("Francesco Totti", UUID.fromString("ba49495a-3bde-494b-96dd-9f3a668d7dfc"));
        users.add(marco);
        users.add(francesco);
        Car focus = new Car(UUID.fromString("16fe24a0-fac0-400e-8e9c-14c8d0c54808"), Brand.FORD, "Focus","EF482LM", new BigDecimal("55.00"), false);
        Car audi = new Car(UUID.fromString("92a99f79-8dff-4d9a-89c0-3c8b67667272"), Brand.AUDI, "Q4 e-tron","GA731NP", new BigDecimal("75.00"), true);
        cars.add(focus);
        cars.add(audi);
        CarBooking booking1 = new CarBooking(
                francesco.getId().toString(),
                focus.getId().toString(),
                today.minusDays(1),
                today,
                today.plusDays(2),
                BigDecimal.valueOf(100.00)
        ) ;
        CarBooking booking2 = new CarBooking(
                marco.getId().toString(),
                audi.getId().toString(),
                today.minusDays(1),
                today.plusDays(3),
                today.plusDays(5),
                BigDecimal.valueOf(150.00)
        );
        bookings.add(booking1);
        bookings.add(booking2);
    }

    @Test
    @DisplayName("Should return an Optional that wrap the saved CarBooking")
    void bookingCarTest1() {
        doNothing().when(carBookingDao).saveBooking(any());
        var startDate = LocalDate.now();
        var endDate = LocalDate.now().plusDays(2);
        //When
        var actual  = underTest.bookingCar(users.get(1), cars.get(0), startDate,endDate);
        //Then
        assertThat(actual.isEmpty()).isEqualTo(false);
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertAll(
                () -> assertThat(actual.get().getUserId()).isEqualTo("ba49495a-3bde-494b-96dd-9f3a668d7dfc"),
                () -> assertThat(actual.get().getCarID()).isEqualTo("16fe24a0-fac0-400e-8e9c-14c8d0c54808"),
                () -> assertThat(actual.get().getStartDate()).isEqualTo(startDate),
                () -> assertThat(actual.get().getEndDate()).isEqualTo(endDate)
        );
        verify(carBookingDao).saveBooking(actual.get());
        verifyNoMoreInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return an empty Optional if user is null")
    void bookingCarTest2() {
        //When
        var actual  = underTest.bookingCar(null, cars.get(0), LocalDate.now(), LocalDate.now().plusDays(2));
        //Then
        assertThat(actual.isEmpty()).isEqualTo(true);
        verifyNoInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return an empty Optional if car is null")
    void bookingCarTest3() {
        //When
        var actual  = underTest.bookingCar(users.get(1), null, LocalDate.now(), LocalDate.now().plusDays(2));
        //Then
        assertThat(actual.isEmpty()).isEqualTo(true);
        verifyNoInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return an empty List of type Car")
    void getAvailableCarsTest1() {
        given(carBookingDao.getBookings()).willReturn(bookings);
        //when
        var actual = underTest.getAvailableCars(new LocalDate[]{LocalDate.now(), LocalDate.now().plusDays(5)}, cars);
        assertThat(actual.size()).isEqualTo(0);
        verify(carBookingDao).getBookings();
        verifyNoMoreInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return only Audi model as available car")
    void getAvailableCarsTest2() {
        given(carBookingDao.getBookings()).willReturn(bookings);
        //when
        var actual = underTest.getAvailableCars(new LocalDate[]{LocalDate.now(), LocalDate.now().plusDays(2)}, cars);
        assertThat(actual.size()).isEqualTo(1);
        assertThat(actual.contains(cars.get(1))).isEqualTo(true);
        assertThat(actual.get(0).getBrand()).isEqualTo(Brand.AUDI);
        verify(carBookingDao).getBookings();
        verifyNoMoreInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return only Ford model as available car")
    void getAvailableCarsTest3() {
        given(carBookingDao.getBookings()).willReturn(bookings);
        //when
        var actual = underTest.getAvailableCars(new LocalDate[]{LocalDate.now().plusDays(3), LocalDate.now().plusDays(5)}, cars);
        assertThat(actual.size()).isEqualTo(1);
        assertThat(actual.contains(cars.get(0))).isEqualTo(true);
        assertThat(actual.get(0).getBrand()).isEqualTo(Brand.FORD);
        verify(carBookingDao).getBookings();
        verifyNoMoreInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return a list of bookings")
    void getAllBookingsTest1() {
        given(carBookingDao.getBookings()).willReturn(bookings);
        //When
        var actual = underTest.getAllBookings();
        assertThat(actual.size()).isEqualTo(2);
        assertThat(actual.contains(bookings.get(0))).isEqualTo(true);
        assertThat(actual.contains(bookings.get(1))).isEqualTo(true);
        //Then
        verify(carBookingDao).getBookings();
        verifyNoMoreInteractions(carBookingDao);
    }

    @Test
    @DisplayName("Should return an empty list")
    void getAllBookingsTest2() {
        given(carBookingDao.getBookings()).willReturn(new ArrayList<>());
        //When
        var actual = underTest.getAllBookings();
        assertThat(actual.isEmpty()).isEqualTo(true);
        //Then
        then(carBookingDao).should().getBookings();
        then(carBookingDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return an Optional that wrap the the given booking")
    void getBookingByIdTest1() {
        given(carBookingDao.findBookingById(anyString())).willReturn(Optional.of(bookings.get(1)));
        var actual = underTest.getBookingById("id");
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.get()).isEqualTo(bookings.get(1));
        then(carBookingDao).should().findBookingById(anyString());
        then(carBookingDao).shouldHaveNoMoreInteractions();
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"null", "''", "'   '"})
    @DisplayName("Should return an empty optional if id is null, empty or a string that contains only blank spaces")
    void getBookingByIdTest2(String id) {
        var actual = underTest.getBookingById(id);
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
        then(carBookingDao).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Should return false if the id is a no valid UUID")
    void cancelBookingTest1() {
        //When
        var id = "fhgjhjkklòà";
        assertThat(underTest.cancelBooking(id)).isEqualTo(false);
        then(carBookingDao).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Should return the given booking if the id is valid and exists")
    void cancelBookingTest2() {
        given(carBookingDao.deleteBookingById(any())).willReturn(true);
        //When
        var id = "16fe24a0-fac0-400e-8e9c-14c8d0c54808";
        assertThat(underTest.cancelBooking(id)).isEqualTo(true);
        then(carBookingDao).should().deleteBookingById(UUID.fromString(id));
        then(carBookingDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return false if the given booking id no exists")
    void cancelBookingTest3() {
        given(carBookingDao.deleteBookingById(any())).willReturn(false);
        //When
        var id = "98ee572a-cb02-435b-a9b6-9c82e85d31a6";
        assertThat(underTest.cancelBooking(id)).isEqualTo(false);
        then(carBookingDao).should().deleteBookingById(UUID.fromString(id));
        then(carBookingDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return the given booking list")
    void getBookingsByUserTest1() {
        given(carBookingDao.getBookingsByUserId(anyString())).willReturn(Collections.singletonList(bookings.get(0)));
        //When
        var actual = underTest.getBookingsByUser("3e07bd0e-3bc8-42ae-849f-2052b7a73600");
        assertThat(actual.isEmpty()).isEqualTo(false);
        assertThat(actual.get(0).getId()).isEqualTo(bookings.get(0).getId());
        then(carBookingDao).should().getBookingsByUserId(anyString());
        then(carBookingDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return an Optional that wraps a LocalDate[] with two valid dates")
    void validateInputDatesTest1() {
        //given
        var formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        var startDate = LocalDate.now().format(formater).toString();
        var endDate = LocalDate.now().plusDays(2).format(formater).toString();
        //when
        var actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(false);
        assertThat(actual.get().length).isEqualTo(2);
        assertThat(actual.get()[0]).isEqualTo(LocalDate.now());
        assertThat(actual.get()[1]).isEqualTo(LocalDate.now().plusDays(2));
    }

    @Test
    @DisplayName("Should return an Optional empty if the start date is before today")
    void validateInputDatesTest2() {
        //given
        var formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        var startDate = LocalDate.now().minusDays(1).format(formater).toString();
        var endDate = LocalDate.now().plusDays(2).format(formater).toString();
        //when
        var actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an Optional empty if the end date is before start date")
    void validateInputDatesTest3() {
        //given
        var formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        var startDate = LocalDate.now().format(formater).toString();
        var endDate = LocalDate.now().minusDays(2).format(formater).toString();
        //when
        var actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("should return an empty Optional if one or both dates are incorrectly formatted")
    void validateInputDatesTest4() {
        //given
        var formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        var startDate = "una data";
        var endDate = LocalDate.now().minusDays(2).format(formater).toString();
        //when
        var actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(true);

        //given
        startDate = LocalDate.now().minusDays(2).format(formater).toString();
        endDate = "una data";
        //when
        actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(true);

        //given
        startDate = "una data";
        endDate = "un'altra data";
        //when
        actual = underTest.validateInputDates(formater, startDate, endDate);
        //then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}