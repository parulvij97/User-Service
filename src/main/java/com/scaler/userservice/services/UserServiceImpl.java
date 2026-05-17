package com.scaler.userservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scaler.userservice.dtos.SendEmailDto;
import com.scaler.userservice.models.Token;
import com.scaler.userservice.models.User;
import com.scaler.userservice.repositories.TokenRepository;
import com.scaler.userservice.repositories.UserRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Service
public class UserServiceImpl implements  UserService{
    private UserRepository userRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private TokenRepository tokenRepository;
    private KafkaTemplate<String, String> kafkaTemplate;
    private ObjectMapper objectMapper;
    public UserServiceImpl(UserRepository userRepository,BCryptPasswordEncoder bCryptPasswordEncoder,TokenRepository tokenRepository,KafkaTemplate<String, String> kafkaTemplate) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tokenRepository = tokenRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Token login(String email, String password) {
        Optional<User> opt = userRepository.findByEmail(email);
        if(opt.isEmpty()){
            // throw an exception or redirect user to signup
            return null;
        }

        User user=opt.get();
        if(!bCryptPasswordEncoder.matches(password,user.getHashedPassword())){
            // throw an exception
            return null;
        }

        Token token=createToken(user);
        return tokenRepository.save(token);
    }

    @Override
    public User signUp(String name, String email, String password)  {
        Optional<User> opt=userRepository.findByEmail(email);
        if(opt.isPresent()){
            // throw an exception or redirect user to login
        }
        User user=new User();
        user.setEmail(email);
        user.setName(name);
        user.setHashedPassword(bCryptPasswordEncoder.encode(password));
        userRepository.save(user);

        SendEmailDto dto=new SendEmailDto();
        dto.setFrom("parulvij97@gmail.com");
        dto.setTo(user.getEmail());
        dto.setSubject("Congratulations For Signing Up");
        dto.setBody("Welcome " + user.getName() + "! Have a nice day!");
        String string=null;
      try {
          string = objectMapper.writeValueAsString(dto);
      }catch(Exception e){
          System.out.println("Something went wrong");
      }
      kafkaTemplate.send("sendEmail",string);

        return user;
    }

    @Override
    public User validateToken(String token) {
        System.out.println("calling validate token");
        Optional<Token> opt=tokenRepository.findByValueAndDeletedFalseAndExpiryAtAfter(token,new Date());
        if(opt.isEmpty()){
            // throw an exception that its invalid token
            // for now returning null as we don't have the exception class created
            return null;
        }
        Token tokn=opt.get();
        User user=tokn.getUser();
        return user;

    }

    @Override
    public void logout(String token) {
        Optional<Token> opt=tokenRepository.findByValueAndDeletedFalse(token);
        if(opt.isEmpty()){
            return;
        }
        Token tokn=opt.get();
        tokn.setDeleted(true);
        tokenRepository.save(tokn);
    }

    private Token createToken(User user){
        Token token=new Token();
        token.setUser(user);
        token.setValue(RandomStringUtils.randomAlphanumeric(128));// we should ideally use UUIDS here
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime expiry=localDateTime.plusDays(30);
        Date date= Date.from(expiry.atZone(ZoneId.systemDefault()).toInstant());
        token.setExpiryAt(date);
        token.setDeleted(false);
        // set the expiry date of the token after 30 days from now
        return token;
    }
}
