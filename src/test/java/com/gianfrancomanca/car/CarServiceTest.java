package com.gianfrancomanca.car;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {
    @Mock
    private CarDao carDao;
    @InjectMocks
    private CarService underTest;

    List<Car> cars = Arrays.asList(
            new Car(UUID.fromString("46aa8cb5-b8c4-4f9c-a119-4d85c4f14f46"), Brand.CUPRA, "Formentor","GC615VS", new BigDecimal("120.00"), false),
            new Car(UUID.fromString("143f8d61-2c73-4302-8f45-90fddc007896"), Brand.FERRARI, "296 GTB","HD853XZ", new BigDecimal("2200.00"), false),
            new Car(UUID.fromString("0fb67966-e677-444d-a4ab-887cb8898c4d"), Brand.RENAULT, "Megane E-Tech Electric", "ZX482QL", new BigDecimal("105.00"), true)
    );

    @Test
    @DisplayName("Should return a list of cars")
    void getCarsTest1() {
        when(carDao.getCars()).thenReturn(cars);
        var actual = underTest.getCars();
        assertThat(actual).isEqualTo(cars);
        assertThat(actual.size()).isEqualTo(3);
        assertThat(actual.get(0).getBrand()).isEqualTo(Brand.CUPRA);
        then(carDao).should().getCars();
        then(carDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return an empty list")
    void getCarsTest2() {
        when(carDao.getCars()).thenReturn(new ArrayList<>());
        var actual = underTest.getCars();
        assertThat(actual.size()).isEqualTo(0);
        assertThrowsExactly(IndexOutOfBoundsException.class, () -> actual.get(0));
        then(carDao).should().getCars();
        then(carDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return a car by its id")
    void getCarByIdTest1() {
        when(carDao.getCarById(any())).thenReturn(Optional.of(cars.getLast()));

        var actual = underTest.getCarById("0fb67966-e677-444d-a4ab-887cb8898c4d");

        assertThat(actual.get()).isNotNull();
        assertThat(actual.get().getBrand()).isEqualTo(Brand.RENAULT);

        then(carDao).should().getCarById(any());
        then(carDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return empty optional")
    void getCarByIdTest2() {
        when(carDao.getCarById(any())).thenReturn(Optional.empty());

        var actual = underTest.getCarById("0fb67966-e677-444d-a4ab-887cb8898c4d");

        assertThat(actual).isEmpty();
        assertThrowsExactly(NoSuchElementException.class, () -> actual.get());

        then(carDao).should().getCarById(any());
        then(carDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should retrieve all car ids")
    void retrieveCarIdsTest1() {
        when(carDao.getCars()).thenReturn(cars);
        var actual = underTest.retrieveCarIds();
        assertThat(actual).isNotNull();
        assertThat(actual.size()).isEqualTo(3);
        assertThat(actual.get(0)).isEqualTo("46aa8cb5-b8c4-4f9c-a119-4d85c4f14f46");
        verify(carDao).getCars();
        verifyNoMoreInteractions(carDao);
    }

    @Test
    @DisplayName("Should retrieve an empty list")
    void retrieveCarIdsTest2() {
        when(carDao.getCars()).thenReturn(new  ArrayList<>());
        var actual = underTest.retrieveCarIds();
        assertThat(actual).isNotNull();
        assertThat(actual.isEmpty()).isTrue();
        verify(carDao).getCars();
        verifyNoMoreInteractions(carDao);
    }

    @Test
    @DisplayName("Should retrieve list of ids string values related to the electric cars")
    void retrieveECarIdsTest1() {
        when(carDao.getCars()).thenReturn(cars);
        var actual = underTest.retrieveECarsIds();
        assertThat(actual.size()).isEqualTo(1);
        assertThat(actual.get(0)).isEqualTo("0fb67966-e677-444d-a4ab-887cb8898c4d");
        assertThat(actual.stream().filter(id ->
                id.equals(cars.get(0).getId().toString())
                ||  id.equals(cars.get(1).getId().toString())).findFirst().isEmpty());
        verify(carDao).getCars();
        verifyNoMoreInteractions(carDao);
    }

    @Test
    @DisplayName("Should retrieve an empty list ")
    void retrieveECarIdsTest2() {
        when(carDao.getCars()).thenReturn(new ArrayList<>());
        var actual = underTest.retrieveECarsIds();
        assertThat(actual.size()).isEqualTo(0);
        assertThrowsExactly(IndexOutOfBoundsException.class, () -> actual.get(0));
        verify(carDao).getCars();
        verifyNoMoreInteractions(carDao);
    }
}
