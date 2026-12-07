package com.gianfrancomanca.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class UserFileDataSourceServiceTest {
    private UserFileDataSourceService underTest;
    @TempDir
    private Path tempDir;
    private String filePath;

    @BeforeEach
    void setUp() throws RuntimeException {
        filePath = tempDir.resolve("user-file-data-source.cs").toString();

        var  users = new ArrayList<User>();
        users.add(new User("Gianfranco Manca", UUID.fromString("d6d0a6fc-a406-4f00-969a-7f5bc16b97cb")));
        users.add(new User("Marco Polo", UUID.fromString("3e07bd0e-3bc8-42ae-849f-2052b7a73600")));
        users.add(new User("Giuseppe Verdi", UUID.fromString("48a60e10-0686-418f-9d61-c2264dd372f8")));
        users.add(new User("Giorgio Gaber", UUID.fromString("ad660246-c985-4367-90e5-f20b5d467f9f")));
        users.add(new User("Francesco Totti", UUID.fromString("ba49495a-3bde-494b-96dd-9f3a668d7dfc")));

        try (FileOutputStream fos =
                     new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(users);
        } catch (IOException e) {
            throw  new RuntimeException(e);
        }


        underTest = new UserFileDataSourceService(filePath);
    }

    @Test
    @DisplayName("Should return all users")
    void getUsersTest1() throws RuntimeException {
        //given
        User user = new User("Gianfranco Manca", UUID.fromString("d6d0a6fc-a406-4f00-969a-7f5bc16b97cb"));
        //When
        var actual = underTest.getUsers();
        //Then
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual).isExactlyInstanceOf(ArrayList.class);
        assertThat(actual).isNotNull();
        assertThat(actual.size()).isEqualTo(5);
        assertThat(actual.contains(user)).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an empty Collection")
    void getUsersTest2() throws RuntimeException {
        //given
        var emptyList = new ArrayList<User>();
        try (FileOutputStream fos =
                     new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(emptyList);
        } catch (IOException e) {
            throw  new RuntimeException(e);
        }
        underTest = new UserFileDataSourceService(filePath);
        //When
        var actual  = underTest.getUsers();
        assertThat(actual).isInstanceOf(Collection.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }

    @Test
    @DisplayName("Should return an Optional that wrap the user with the given user-id")
    void getUserByIdTest1() throws RuntimeException{
        //given
        underTest = new UserFileDataSourceService(filePath);
        String  userId = "d6d0a6fc-a406-4f00-969a-7f5bc16b97cb";
        //When
        var actual = underTest.getUserById(userId);
        //Then
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getName()).isEqualTo("Gianfranco Manca");
        assertThat(actual.get().getId().toString()).isEqualTo(userId);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {"27609a37-0363-4b90-8536-c595e3c8045b", "-0363-4b90-8536-", "''", "'   '", "null"})
    @DisplayName("Should return an empty Optional when the given user-id is no valid UUID")
    void getUserByIdTest2 (String userId) throws RuntimeException {
        //given
        //When
        var actual = underTest.getUserById(userId);
        //Then
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}