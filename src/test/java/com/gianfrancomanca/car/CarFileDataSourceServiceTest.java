package com.gianfrancomanca.car;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CarFileDataSourceServiceTest {
    private  CarFileDataSourceService underTest;
    @TempDir
    private Path   tempDir;
    private String filePath;

    @BeforeEach
    void setUp() throws RuntimeException {
        filePath = tempDir.resolve("car-file-data-source.cs").toString();

        var cars = new ArrayList<Car>();
        cars.add(new Car(UUID.fromString("16fe24a0-fac0-400e-8e9c-14c8d0c54808"), Brand.FORD, "Focus","EF482LM", new BigDecimal("55.00"), false));
        cars.add(new Car(UUID.fromString("92a99f79-8dff-4d9a-89c0-3c8b67667272"), Brand.AUDI, "Q4 e-tron","GA731NP", new BigDecimal("75.00"), true));
        cars.add(new Car(UUID.fromString("86c81e49-c649-4716-b4bb-a9d2afd9e68e"), Brand.MERCEDES, "Class C","HB294RT", new BigDecimal("110.00"), false));
        cars.add(new Car(UUID.fromString("2c4c4b47-3eac-41c5-93df-67258fc9b306"), Brand.CUPRA, "Formentor","GC615VS", new BigDecimal("120.00"), false));
        cars.add(new Car(UUID.fromString("ef0b263e-6ab5-49d8-92b1-bdf32117ff67"), Brand.FERRARI, "296 GTB","HD853XZ", new BigDecimal("2200.00"), false));
        cars.add(new Car(UUID.fromString("120d0a56-fe20-4398-b593-5e35b8f1a64c"), Brand.RENAULT, "Megane E-Tech Electric", "ZX 482 QL", new BigDecimal("105.00"), true));

        try (FileOutputStream fos =
                     new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(cars);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        underTest = new CarFileDataSourceService(filePath);
    }

    @Test
    @DisplayName("Should return all cars")
    void getCarsTest1() throws RuntimeException {
        //given
        Car car =
                new Car(UUID.fromString("2c4c4b47-3eac-41c5-93df-67258fc9b306"), Brand.CUPRA, "Formentor","GC615VS", new BigDecimal("120.00"), false);
        //When
        var actual  = underTest.getCars();
        //Then
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual).isNotNull();
        assertThat(actual.size()).isEqualTo(6);
        assertThat(actual.contains(car)).isEqualTo(true);
        assertThat(actual.get(3).getBrand()).isEqualTo(Brand.CUPRA);
    }

    @Test
    @DisplayName("Should return an empty collection if there are no cars")
    void getCarsTest2() throws RuntimeException {
        //given
        var emptyList = new ArrayList<Car>();
        try (FileOutputStream fos =
                     new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(emptyList);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        underTest = new CarFileDataSourceService(filePath);
        //When
        var actual  = underTest.getCars();
        //Then
        assertThat(actual).isInstanceOf(ArrayList.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an empty collection if cars is null")
    void getCarsTest3() throws RuntimeException {
        //given
        try (FileOutputStream fos =
                     new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        underTest = new CarFileDataSourceService(filePath);
        //When
        var actual  = underTest.getCars();
        //Then
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an Optional that wrap the car with the given user-id")
    void getCarByIdTest1() throws RuntimeException {
        //given
        underTest = new CarFileDataSourceService(filePath);
        String  carId = "2c4c4b47-3eac-41c5-93df-67258fc9b306";
        //When
        var actual = underTest.getCarById(carId);
        //Then
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getName()).isEqualTo("Formentor");
        assertThat(actual.get().getId().toString()).isEqualTo(carId);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"27609a37-0363-4b90-8536-c595e3c8045b", "-4b90-8536-", "''", "'   '", "null"})
    @DisplayName("Should return an empty Optional when the given car-id no exists or is no valid")
    void getCarByIdTest2(String userId) throws RuntimeException {
        //given
        underTest = new CarFileDataSourceService(filePath);
        //When
        var actual = underTest.getCarById(userId);
        //Then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}