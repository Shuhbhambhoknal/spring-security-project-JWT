package com.photostudio.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

//@Component: Tells Spring to create and manage this class as a bean.
//@RequiredArgsConstructor: Lombok automatically generates a constructor for the final variables.
//extends OncePerRequestFilter: Ensures the filter runs once per request dispatch.
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    //    JwtService
//    Validates JWT tokens.
//    Extracts usernames from tokens.
//    UserDetailsService
//    Loads user information from the database.
//    Provides username, password, roles, and account status.
//    Purpose: These two services help verify the token and identify the user.
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;


    //@Override: Overrides the method provided by OncePerRequestFilter.
    //HttpServletRequest request: Contains incoming API request information.
    //HttpServletResponse response: Represents the HTTP response.
    //FilterChain filterChain: Allows the request to move to the next filter.
    //throws ServletException, IOException: Declares exceptions that may occur during request processing.
    //Processes incoming HTTP requests to check JWT authentication
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {

        //Reads the Authorization header from the incoming HTTP request. Gets the JWT token information from the request header
        final String authHeader = request.getHeader("Authorization");

        // Skip filter if Authorization header is missing or doesn't start with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        //Removes the first seven characters (Bearer ) from the header
        final String jwt = authHeader.substring(7);

        // Validate token and populate Spring Security context if not already authenticated

        //Calls your JwtService to check: Whether the token format is correct. Whether its signature is valid. Whether the token has expired.
        // then Checks whether the current request already has an authenticated user stored in Spring Security's context.
        //SecurityContextHolder: Holds security information for the current execution context.
        //getContext(): Retrieves the security context.
        //getAuthentication(): Retrieves the current authentication object.
        //== null: Checks whether no authentication object exists.
        if (jwtService.validateToken(jwt) && SecurityContextHolder.getContext().getAuthentication() == null) {

            //Calls your JwtService to extract the username from the JWT's sub claim.
            String username = jwtService.extractUsername(jwt);

            // UserDetails is a Spring Security interface that provides user information. Loads user information using the extracted username.
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

           /* Creates a Spring Security authentication object. It receives three parameters. 1) userDetails-Represents the authenticated user. 2) null: Represents credentials
            Why null? Because the JWT has already been validated, so the user's password is not required here. 3) userDetails.getAuthorities() - Gets the user's roles or permissions.*/
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            // Adds extra HTTP request information to the authentication object
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            //It tells Spring Security that the current request has an authenticated user
            //Stores the authenticated user in Spring Security's security context
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        //Passes the request to the next filter.
        filterChain.doFilter(request, response);
    }
}
