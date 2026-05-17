package com.scaler.userservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import java.util.UUID;

@SpringBootTest
class UserServiceApplicationTests {

    @Autowired
    private RegisteredClientRepository registeredClientRepository;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Test
    void contextLoads() {
    }

    /*@Test // since we have created and stored it in the database im commenting it out as i don't want it to run
    public void addSampleClient() {
        RegisteredClient oidcClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("cred-client")
                .clientSecret(bCryptPasswordEncoder.encode("secret")) // bcrypt will be managing this
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("https://oauth.pstmn.io/v1/callback")
                .postLogoutRedirectUri("http://127.0.0.1:8080/")
                .scope(OidcScopes.OPENID) // scope are the permissions that we give what they can see
                .scope(OidcScopes.PROFILE)
                .scope("USEREMAIL")
                .clientSettings(
                        ClientSettings.builder()
                                .requireAuthorizationConsent(true)
                                .build()
                )
                .build();

        registeredClientRepository.save(oidcClient);
    }*/
        // our client is postman they have already built the support for oauth and they say that u have to give the redirecturi to what postman expects
        // as we don't have anything related to logout so we don't touch that leaved as it is
        // we would have to build the api that on which apps will register themselves and google will provide client id and secret key that api google has built but w ehave to build in our case but we know how to build it
        // so we are hardcoding the value for now like above
    }
