package com.gianfrancomanca.car;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CarArrayDataSourceServiceTest {

    private final CarArrayDataSourceService underTest = new CarArrayDataSourceService();

    @Test
    @DisplayName("Should return the list of cars")
    void getCarsTest() {
        //When
        var actual = underTest.getCars();
        //Then
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual).isNotNull();
        assertThat(actual.size()).isEqualTo(6);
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

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"27609a37-0363-4b90-8536-c595e3c8045b","null", "''", "'   '", "4716-b4bb-a9d2af"})
    @DisplayName("Should return an empty optional if the id not found or no valid")
    void getCarByIdTest2(String carId) {
        //When
        var actual = underTest.getCarById(carId);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}