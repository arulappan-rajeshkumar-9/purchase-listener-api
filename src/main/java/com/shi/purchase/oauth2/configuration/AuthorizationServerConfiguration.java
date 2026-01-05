package com.shi.purchase.oauth2.configuration;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.InMemoryTokenStore;
import org.springframework.security.oauth2.provider.token.store.redis.RedisTokenStore;

import com.shi.purchase.controller.AppConstants;

@Configuration
@EnableAuthorizationServer
public class AuthorizationServerConfiguration extends AuthorizationServerConfigurerAdapter {

	@Value("${basic.auth.client.id}")
	private String clientId;
	@Value("${basic.auth.client.pass}")
	private String clientPass;
	@Value("${spring.profiles.active:}")
	private String activeProfiles;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	RedisConnectionFactory redisConnectionFactory;

//	@Bean
//	public TokenStore tokenStore() {
//		return new RedisTokenStore(redisConnectionFactory);
//	}

    @Bean
    public TokenStore tokenStore() {
        return new InMemoryTokenStore();	
    }

	@Override
	public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
		if (StringUtils.isNotBlank(activeProfiles) && "UAT".equalsIgnoreCase(activeProfiles)) {
			clients.inMemory().withClient(clientId).secret(passwordEncoder().encode(clientPass))
					.authorizedGrantTypes(AppConstants.GRANT_TYPE_PASSWORD, AppConstants.AUTHORIZATION_CODE,
							AppConstants.REFRESH_TOKEN, AppConstants.IMPLICIT)
					.scopes(AppConstants.SCOPE_READ, AppConstants.SCOPE_WRITE, AppConstants.TRUST)
					.accessTokenValiditySeconds(AppConstants.TOKEN_VALID_FOREVER)
					.refreshTokenValiditySeconds(AppConstants.REF_VALID_FOREVER).and()
					.withClient(AppConstants.BANCS_UAT_CLIENT_ID)
					.secret(passwordEncoder().encode(AppConstants.BANCS_UAT_CLIENT_PASSWORD))
					.authorizedGrantTypes(AppConstants.GRANT_TYPE_PASSWORD, AppConstants.AUTHORIZATION_CODE,
							AppConstants.REFRESH_TOKEN, AppConstants.IMPLICIT)
					.scopes(AppConstants.SCOPE_READ, AppConstants.SCOPE_WRITE, AppConstants.TRUST)
					.accessTokenValiditySeconds(AppConstants.TOKEN_VALID_FOREVER)
					.refreshTokenValiditySeconds(AppConstants.REF_VALID_FOREVER);
		} else {
			clients.inMemory().withClient(clientId).secret(passwordEncoder().encode(clientPass))
					.authorizedGrantTypes(AppConstants.GRANT_TYPE_PASSWORD, AppConstants.AUTHORIZATION_CODE,
							AppConstants.REFRESH_TOKEN, AppConstants.IMPLICIT)
					.scopes(AppConstants.SCOPE_READ, AppConstants.SCOPE_WRITE, AppConstants.TRUST)
					.accessTokenValiditySeconds(AppConstants.TOKEN_VALID_FOREVER)
					.refreshTokenValiditySeconds(AppConstants.REF_VALID_FOREVER);
		}

	}

	@Override
	public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
		endpoints.pathMapping("/oauth/token", "/purchase-list/oauth/token").tokenStore(tokenStore())
				.authenticationManager(authenticationManager);
	}

//	@Override
//	public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
//		endpoints.tokenStore(tokenStore()).authenticationManager(authenticationManager);
//	}

	private PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
}
