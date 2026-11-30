package com.gianfrancomanca.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class UserArrayDataSourceServiceTest {
    private final UserArrayDataSourceService underTest = new UserArrayDataSourceService();

    @Test
    @DisplayName("Should return the list of users")
    void getUsersTest() {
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
    @DisplayName("Should return an Optional that wrap the the given user")
    void getUserByIdTest1() {
        //given
        String id  = "d6d0a6fc-a406-4f00-969a-7f5bc16b97cb";
        //When
        var actual = underTest.getUserById(id);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isPresent()).isEqualTo(true);
        assertThat(actual.get().getName()).isEqualTo("Gianfranco Manca");
        assertThat(actual.get().getId().toString()).isEqualTo(id);
    }

    @Test
    @DisplayName("Should return an empty Optional if the id is not found")
    void getUserByIdTest2() {
        //given
        String id  = "d6d0a6fc-a406-4f00-969a";
        //When
        var actual = underTest.getUserById(id);
        //Then
        assertThat(actual).isExactlyInstanceOf(Optional.class);
        assertThat(actual.isEmpty()).isEqualTo(true);
    }
}