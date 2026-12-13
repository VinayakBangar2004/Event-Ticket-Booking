package com.eventbooking.service;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.eventbooking.dto.request.*;
import com.eventbooking.entity.AppUser;
import com.eventbooking.enums.UserRole;
import com.eventbooking.exception.BusinessException;
import com.eventbooking.repository.UserRepository;
import com.eventbooking.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
@ExtendWith(MockitoExtension.class) class AuthServiceTest {
 @Mock UserRepository users;@Mock PasswordEncoder encoder;@Mock JwtService jwt;@InjectMocks AuthService service;
 private AppUser user;
 @BeforeEach void setup(){user=new AppUser("Rae User","rae@example.com","hashed",UserRole.USER);ReflectionTestUtils.setField(user,"id",4L);}
 @Test void registrationHashesPasswordAndAlwaysCreatesUserRole(){when(users.existsByEmailIgnoreCase("rae@example.com")).thenReturn(false);when(encoder.encode("GoodPass9!")).thenReturn("hashed");when(users.save(any())).thenAnswer(i->i.getArgument(0));when(jwt.generate(any())).thenReturn("signed-token");
  var result=service.register(new RegisterRequest(" Rae User ","RAE@example.com","GoodPass9!"));
  assertThat(result.token()).isEqualTo("signed-token");assertThat(result.user().role()).isEqualTo(UserRole.USER);assertThat(result.user().email()).isEqualTo("rae@example.com");verify(encoder).encode("GoodPass9!");}
 @Test void duplicateRegistrationReturnsConflict(){when(users.existsByEmailIgnoreCase("rae@example.com")).thenReturn(true);
  assertThatThrownBy(()->service.register(new RegisterRequest("Rae User","rae@example.com","GoodPass9!"))).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.CONFLICT);verify(users,never()).save(any());}
 @Test void loginReturnsTokenForMatchingPassword(){when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(encoder.matches("GoodPass9!","hashed")).thenReturn(true);when(jwt.generate(user)).thenReturn("signed-token");
  var result=service.login(new LoginRequest("rae@example.com","GoodPass9!"));assertThat(result.token()).isEqualTo("signed-token");assertThat(result.user().id()).isEqualTo(4L);}
 @Test void loginUsesSameUnauthorizedErrorForUnknownUserAndWrongPassword(){when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(encoder.matches("wrong","hashed")).thenReturn(false);
  assertThatThrownBy(()->service.login(new LoginRequest("rae@example.com","wrong"))).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
  when(users.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());assertThatThrownBy(()->service.login(new LoginRequest("missing@example.com","wrong"))).isInstanceOf(BusinessException.class).hasMessage("Email or password is incorrect");}
}
