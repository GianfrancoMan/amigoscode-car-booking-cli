package com.gianfrancomanca.user;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    UserDao userDao;
    @InjectMocks
    UserService underTest;

    List<User> users = Arrays.asList(
            new User("Cristoforo Colombo", UUID.fromString("43fceec6-80e3-407e-8766-2652c21978d1")),
            new User("Galileo Galilei", UUID.fromString("e0df02f5-0234-4f4a-a281-c14163d5eaf0")),
            new User("Leonardo da Vinci", UUID.fromString("4a8833f9-a652-4487-a81e-1c9de3a9ce91"))
            );

    @Test
    @DisplayName("Should return user by id")
    void getUserByIdTest1() {
        given(underTest.getUserById(anyString())).willReturn(Optional.of(users.get(1)), Optional.of(users.get(2)));
        var actual = underTest.getUserById("e0df02f5-0234-4f4a-a281-c14163d5eaf0");
        assertThat(actual.get().getName()).isEqualTo("Galileo Galilei");
        actual = underTest.getUserById("4a8833f9-a652-4487-a81e-1c9de3a9ce91");
        assertThat(actual.get().getName()).isEqualTo("Leonardo da Vinci");
        then(userDao).should(times(2)).getUserById(any());
        then(userDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return optional empty")
    void getUserByIdTest2() {
        given(underTest.getUserById(anyString())).willReturn(Optional.empty());
        var actual = underTest.getUserById("e0df02f5-0234-4f4a-b691-c14163d5cbq8");
        assertThat(actual).isEmpty();
        then(userDao).should().getUserById(any());
        then(userDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return all users")
    void getAllUsersTest1() {
        given(underTest.getAllUsers()).willReturn(users);
        assertThat(underTest.getAllUsers()).isEqualTo(users);
        then(userDao).should().getUsers();
        then(userDao).shouldHaveNoMoreInteractions();
    }

    @Test
    @DisplayName("Should return an empty list")
    void getAllUsersTest() {
        given(underTest.getAllUsers()).willReturn(new ArrayList<>());
        assertThat(underTest.getAllUsers().size()).isEqualTo(0);
        then(userDao).should().getUsers();
        then(userDao).shouldHaveNoMoreInteractions();
    }
}