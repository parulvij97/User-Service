package com.scaler.userservice.security.services;

import com.scaler.userservice.models.User;
import com.scaler.userservice.repositories.UserRepository;
import com.scaler.userservice.security.models.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    // we are simply returning the user details object by fetching it from the DB
    // It is spring's responsibility to do the matching from the password entered from the browser
    // they have already created this exception as we checked there was a class named this
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {// this was the method's signature only
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) {
            throw new UsernameNotFoundException("Not found");
        }
        User user = opt.get();// userdetails is also an interface because they knew that people will override this
        // one option is to make user implement the userdetails but bad idea to change the model
        return new CustomUserDetails(user);
    }
}

