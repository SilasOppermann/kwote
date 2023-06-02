package backend.Kwote.services;


import backend.Kwote.dtos.*;
import backend.Kwote.entities.AddressEntity;
import backend.Kwote.entities.ProfileImageEntity;
import backend.Kwote.entities.ReportEntity;
import backend.Kwote.entities.UserEntity;
import backend.Kwote.enums.Role;
import backend.Kwote.repositories.AddressCrudRepository;
import backend.Kwote.repositories.ProfileImageCrudRepository;
import backend.Kwote.repositories.UserCrudRepository;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.server.ResponseStatusException;

import javax.security.auth.login.AccountLockedException;
import java.util.*;

import static org.springframework.http.HttpStatus.*;


@Service
public class AuthService {
    @Autowired
    UserCrudRepository userCrudRepository;
    @Autowired
    JwtService jwtService;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    ProfileImageCrudRepository profileImageCrudRepository;
    @Autowired
    AddressCrudRepository addressCrudRepository;

    public AuthResponseDto getAuthentication(String token){
        return convertUserEntityToAuthResponseDto(jwtService.getUserEntityByTokenSubject(token));
    }

    public ResponseEntity<?> loginUser(LoginDto loginDto) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    )
            );

        } catch (BadCredentialsException badCredentialsException) {
            return new ResponseEntity<>(badCredentialsException.getMessage(), UNAUTHORIZED);

        } catch (AccountStatusException accountStatusException) {

            if (accountStatusException.getMessage().equals("User account is locked")) {
                return new ResponseEntity<>(accountStatusException, LOCKED);
            } else if (accountStatusException.getMessage().equals("User is disabled")) {
                return new ResponseEntity<>(accountStatusException, TOO_EARLY);
            }
        }


        var user = userCrudRepository.findByEmail(loginDto.getEmail()).orElseThrow();
            return new ResponseEntity<>(convertUserEntityToAuthResponseDto(user), HttpStatus.ACCEPTED);
    }

    public AuthResponseDto createUser(RegisterDto newUser) {
        UserEntity newUserEntity = userEntityFromRegisterDto(newUser, new UserEntity());

        //!!!!!!!!!!!!!!!!!!!!Ausklammern wenn companyuser gleich freigeschaltet sein soll

        if(newUserEntity.role()==Role.COMPANY) {
            newUserEntity.role(Role.TRIAL);
        }

        userCrudRepository.save(newUserEntity);
        return convertUserEntityToAuthResponseDto(newUserEntity);
    }

  private UserEntity userEntityFromRegisterDto(RegisterDto newUser, UserEntity userEntity) {
        return userEntity
                .firstName(newUser.getFirstName())
                .lastName(newUser.getLastName())
                .email(newUser.getEmail())
                .password(passwordEncoder.encode(newUser.getPassword()))
                .role(newUser.getRole());
    }

    public AuthResponseDto convertUserEntityToAuthResponseDto(UserEntity userEntity) {
        Map claims = new HashMap<String, Object>();
        claims.put("role", userEntity.role());
        Optional<AddressEntity> addressEntityOptional = addressCrudRepository.findAddressEntitiesByUserEntityAndPrimaryAddressIsTrue(userEntity);
        Optional<ProfileImageEntity> profileImageEntity = profileImageCrudRepository.findProfileImageEntityByUserEntity(userEntity);
        return AuthResponseDto.builder()
                .jwt(jwtService.generateToken(claims, userEntity))
                .user(UserDto.builder()
                        .userId(userEntity.userId())
                        .firstName(userEntity.firstName())
                        .lastName(userEntity.lastName())
                        .email(userEntity.email())
                        .role(userEntity.role())
                        .address(addressEntityOptional.isPresent()
                                ?
                                AddressDto
                                        .builder()
                                        .streetName(addressEntityOptional.get().streetName())
                                        .streetNumber(addressEntityOptional.get().streetNumber())
                                        .city(addressEntityOptional.get().city())
                                        .zip(addressEntityOptional.get().zip())
                                        .country(addressEntityOptional.get().country())
                                        .build()
                                :
                                null
                        )
                        .profileImageUrl(profileImageEntity.isPresent()?
                                "/api/images/profile/"+profileImageEntity.get().imageId()
                                :null)
                        .build())
                .build();
    }


}
