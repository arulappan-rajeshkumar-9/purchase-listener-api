package com.shi.purchase.oauth2.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.shi.purchase.oauth2.entity.AppUser;
import com.shi.purchase.oauth2.repository.AppUserRepository;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class DefaultAuthenticationProvider implements AuthenticationProvider,UserDetailsService {
	
	private static final Logger logger = LoggerFactory.getLogger(DefaultAuthenticationProvider.class);

    private AppUserRepository appUserRepository;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
    	logger.info("Authenticate User Starts");
    	
    	
        Optional<AppUser> appUser = appUserRepository.findByUserName(authentication.getName());
        
        if(appUser.isPresent()) {
            AppUser user = appUser.get();
            String username = authentication.getName();
            String password = (String)authentication.getCredentials();
            
            if(username.equalsIgnoreCase(user.getUsername()) &&
               password.equalsIgnoreCase(user.getPassword())) {
                return new UsernamePasswordAuthenticationToken(
                		user.getUsername(),
                		user.getPassword(),
                        Collections.singleton(new SimpleGrantedAuthority(user.getRoles()))
                );
            }
        }
        logger.info("Authenticate User Ends");
        throw new UsernameNotFoundException("User not found");
    }
    
    

    
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
    	Optional<AppUser> appUser = appUserRepository.findByUserName(userId);
		AppUser user=null;
		UserDetails userDetails = null;
		if( appUser.isPresent())
		{
			user =appUser.get();
			userDetails=new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), getAuthority());
		}
		return userDetails;
	}
    
    private List<SimpleGrantedAuthority> getAuthority() {
		return Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN"));
	}
    
    
    
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}

