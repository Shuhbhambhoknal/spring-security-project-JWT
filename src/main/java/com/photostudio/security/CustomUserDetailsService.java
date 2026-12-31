package com.photostudio.security;

import com.photostudio.model.User;
import com.photostudio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
//CustomUserDetailsService loads user information from the database and provides it to Spring Security for authentication.
//@Service → Registers this class as a Spring-managed service.
//@RequiredArgsConstructor → Automatically creates a constructor to inject UserRepository.
//implements UserDetailsService → Implements Spring Security's interface for loading users by username.

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    //Communicates with the database to fetch user information
    private final UserRepository userRepository;

    //Loads user details using the provided username
    //Receives the username, such as "shubham".
    //Calls userRepository.findByUsername(username).
    //Searches for the user in the database.
    //If found, returns the User entity.
    //If not found, throws UsernameNotFoundException.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        //Converts your application's User entity into a UserDetails object that Spring Security understands
        return new CustomUserDetails(user);
    }
}

