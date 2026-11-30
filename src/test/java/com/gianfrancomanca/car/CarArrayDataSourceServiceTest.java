package com.gianfrancomanca.car;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CarArrayDataSourceServiceTest {

    private final CarArrayDataSourceService underTest = new CarArrayDataSourceService();

    @Test
    @DisplayName("Should return the list of cars")
    void getCarsTest() {
        //given
        Car car = new Car(UUID.fromString(
                "86c81e49-c649-4716-b4bb-a9d2afd9e68e"),
                Brand.MERCEDES,
                "Class C","HB294RT",
                new BigDecimal("110.00"),
                false
        );
        //When
        var actual = underTest.getCars();
        //Then
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual).isNotNull();
        assertThat(actual.size()).isEqualTo(6);
        assertThat(actual.contains(car)).isEqualTo(true);
        assertThat(actual.get(2).getBrand()).isEqualTo(Brand.MERCEDES);
    }

    @Test
    @DisplayName("Should return an Optional that wrap the car with the given car-id")
    void getCarByIdTest1() {
        //given
        String carId = "86c81e49-c649-4716-b4bb-a9d2afd9e68e";
        //When
        var actual = underTest.getCarById(carId);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getBrand()).isEqualTo(Brand.MERCEDES);
        assertThat(actual.get().getId().toString()).isEqualTo(carId);
    }

    @Test
    @DisplayName("Should return an empty optional if the id not found")
    void getCarByIdTest2() {
        //given
        String carId = "4716-b4bb-a9d2af";
        //When
        var actual = underTest.getCarById(carId);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}