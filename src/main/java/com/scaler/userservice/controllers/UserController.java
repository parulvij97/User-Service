package com.scaler.userservice.controllers;

import com.scaler.userservice.dtos.*;
import com.scaler.userservice.models.Token;
import com.scaler.userservice.models.User;
import com.scaler.userservice.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto loginRequestDto) {
        Token token=userService.login(loginRequestDto.getEmail(),loginRequestDto.getPassword());
        if(token==null)
            return null;
        LoginResponseDto loginResponseDto=new LoginResponseDto();
        loginResponseDto.setToken(token);
        return loginResponseDto;
    }


    @PostMapping("/signUp")
    public SignUpResponseDto signUp(@RequestBody SignUpRequestDto signUpRequestDto){
        User user=userService.signUp(signUpRequestDto.getName(),signUpRequestDto.getEmail(),signUpRequestDto.getPassword());
        SignUpResponseDto signUpResponseDto=new SignUpResponseDto();
        signUpResponseDto.setUser(user);
        return signUpResponseDto;
    }

    @PostMapping("/validate")
    public UserDto validateToken(@RequestHeader("Authorization") String token){
        User user=userService.validateToken(token);
        if(user==null)
            return null;
        UserDto userDto=new UserDto();
        userDto.setEmail(user.getEmail());
        userDto.setName(user.getName());
        userDto.setRoles(user.getRoles());
        return userDto;

    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequestDto logoutRequestDto){
        userService.logout(logoutRequestDto.getToken());
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
